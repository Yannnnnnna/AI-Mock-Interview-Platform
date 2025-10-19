package com.ruoyi.framework.web.service;

import javax.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import com.ruoyi.common.constant.CacheConstants;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.exception.user.BlackListException;
import com.ruoyi.common.exception.user.CaptchaException;
import com.ruoyi.common.exception.user.CaptchaExpireException;
import com.ruoyi.common.exception.user.UserNotExistsException;
import com.ruoyi.common.exception.user.UserPasswordNotMatchException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.MessageUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.ip.IpUtils;
import com.ruoyi.framework.manager.AsyncManager;
import com.ruoyi.framework.manager.factory.AsyncFactory;
import com.ruoyi.framework.security.context.AuthenticationContextHolder;
import com.ruoyi.system.service.ISysConfigService;
import com.ruoyi.system.service.ISysUserService;

/**
 * 登录校验方法
 * 这个类提供了处理用户登录验证的方法。
 *
 * @author ruoyi
 */
@Component // 将这个类标记为 Spring 组件，使其能够被 Spring 容器扫描并进行依赖注入。
public class SysLoginService {

    @Autowired // 自动注入 TokenService 的实例。
    private TokenService tokenService;

    @Resource // 注入 AuthenticationManager，这是 Spring Security 认证的关键组件。
    private AuthenticationManager authenticationManager;

    @Autowired // 注入 RedisCache，用于与 Redis 缓存进行交互。
    private RedisCache redisCache;

    @Autowired // 注入用户服务，用于执行与用户相关的数据库操作。
    private ISysUserService userService;

    @Autowired // 注入配置服务，用于获取系统配置信息。
    private ISysConfigService configService;

    /**
     * 登录验证
     * 处理用户登录流程。
     *
     * @param username 用户名 用户输入的用户名。
     * @param password 密码 用户输入的密码。
     * @param code     验证码 用户输入的验证码。
     * @param uuid     唯一标识 验证码会话的唯一标识符。
     * @return 结果 成功登录后生成的认证令牌字符串。
     */
    public String login(String username, String password, String code, String uuid) {
        // 验证码校验
        // 首先，验证用户提交的验证码。
        validateCaptcha(username, code, uuid);
        // 登录前置校验
        // 执行登录前的预检查，例如用户名/密码格式和 IP 黑名单。
        loginPreCheck(username, password);

        // 用户验证
        Authentication authentication = null;
        try {
            // 使用用户名和密码创建一个认证令牌。
            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(username, password);
            // 将认证令牌存储在线程局部上下文中，以便在认证过程中可以访问。
            AuthenticationContextHolder.setContext(authenticationToken);
            // 尝试使用 Spring Security 的 AuthenticationManager 进行用户认证。
            // 这个方法会委托给 UserDetailsServiceImpl.loadUserByUsername 来加载用户详情。
            authentication = authenticationManager.authenticate(authenticationToken);
        } catch (Exception e) {
            // 捕获认证过程中可能发生的任何异常。
            if (e instanceof BadCredentialsException) {
                // 如果认证失败是由于凭据不正确（用户名/密码不匹配），
                // 异步记录登录失败信息，并抛出 UserPasswordNotMatchException 异常。
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.password.not.match")));
                throw new UserPasswordNotMatchException();
            } else {
                // 对于其他认证错误，异步记录失败信息（包含异常消息），
                // 并重新抛出通用的 ServiceException。
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, e.getMessage()));
                throw new ServiceException(e.getMessage());
            }
        } finally {
            // 无论认证成功还是失败，都必须在认证尝试后清除认证上下文。
            AuthenticationContextHolder.clearContext();
        }
        // 如果认证成功，异步记录登录成功信息。
        AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_SUCCESS, MessageUtils.message("user.login.success")));
        // 获取已认证用户的主要信息（LoginUser 对象）。
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        // 在数据库中记录详细的登录信息（如 IP 地址和登录日期）。
        recordLoginInfo(loginUser.getUserId());
        // 生成token
        // 为已登录用户生成并返回一个认证令牌（例如 JWT）。
        return tokenService.createToken(loginUser);
    }

    /**
     * 校验验证码
     * 验证用户输入的验证码是否正确。
     *
     * @param username 用户名 用于记录日志。
     * @param code     验证码 用户输入的验证码。
     * @param uuid     唯一标识 验证码会话的唯一标识符。
     * @return 结果 无返回值（void）。
     */
    public void validateCaptcha(String username, String code, String uuid) {
        // 检查系统配置中是否启用了验证码验证。
        boolean captchaEnabled = configService.selectCaptchaEnabled();
        if (captchaEnabled) {
            // 使用 UUID 构造 Redis 中存储验证码的键。
            String verifyKey = CacheConstants.CAPTCHA_CODE_KEY + StringUtils.nvl(uuid, "");
            // 从 Redis 中检索存储的验证码。
            String captcha = redisCache.getCacheObject(verifyKey);
            if (captcha == null) {
                // 如果在 Redis 中找不到验证码（例如，已过期），异步记录登录失败信息，
                // 并抛出 CaptchaExpireException 异常。
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.jcaptcha.expire")));
                throw new CaptchaExpireException();
            }
            // 检索后从 Redis 中删除验证码，以防止重复使用。
            redisCache.deleteObject(verifyKey);
            // 比较用户提供的验证码与存储的验证码（不区分大小写）。
            if (!code.equalsIgnoreCase(captcha)) {
                // 如果验证码不匹配，异步记录登录失败信息，并抛出 CaptchaException 异常。
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.jcaptcha.error")));
                throw new CaptchaException();
            }
        }
    }

    /**
     * 登录前置校验
     * 在尝试用户认证之前执行预检查。
     *
     * @param username 用户名 用户名。
     * @param password 用户密码 密码。
     */
    public void loginPreCheck(String username, String password) {
        // 用户名或密码为空 错误
        // 检查用户名或密码是否为空。
        if (StringUtils.isEmpty(username) || StringUtils.isEmpty(password)) {
            // 记录登录失败信息，并抛出 UserNotExistsException（尽管抛出一个更具体的“凭据为空”异常可能更清晰）。
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("not.null")));
            throw new UserNotExistsException();
        }
        // 密码如果不在指定范围内 错误
        // 检查密码长度是否在允许的范围内。
        if (password.length() < UserConstants.PASSWORD_MIN_LENGTH
                || password.length() > UserConstants.PASSWORD_MAX_LENGTH) {
            // 记录登录失败信息，并抛出 UserPasswordNotMatchException。
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.password.not.match")));
            throw new UserPasswordNotMatchException();
        }
        // 用户名不在指定范围内 错误
        // 检查用户名长度是否在允许的范围内。
        if (username.length() < UserConstants.USERNAME_MIN_LENGTH
                || username.length() > UserConstants.USERNAME_MAX_LENGTH) {
            // 记录登录失败信息，并抛出 UserPasswordNotMatchException（同样，针对用户名长度的更具体异常可能更好）。
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.password.not.match")));
            throw new UserPasswordNotMatchException();
        }
        // IP黑名单校验
        // 从系统配置中获取 IP 黑名单列表。
        String blackStr = configService.selectConfigByKey("sys.login.blackIPList");
        // 检查当前客户端的 IP 地址是否在黑名单中。
        if (IpUtils.isMatchedIp(blackStr, IpUtils.getIpAddr())) {
            // 如果 IP 被列入黑名单，记录登录失败信息，并抛出 BlackListException 异常。
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("login.blocked")));
            throw new BlackListException();
        }
    }

    /**
     * 记录登录信息
     * 在数据库中记录用户的登录信息（IP 地址和登录日期）。
     *
     * @param userId 用户ID 已登录用户的 ID。
     */
    public void recordLoginInfo(Long userId) {
        SysUser sysUser = new SysUser();
        sysUser.setUserId(userId);
        // 设置当前的登录 IP 地址。
        sysUser.setLoginIp(IpUtils.getIpAddr());
        // 设置当前的登录日期。
        sysUser.setLoginDate(DateUtils.getNowDate());
        // 在数据库中更新用户的资料，包含新的登录信息。
        userService.updateUserProfile(sysUser);
    }
}