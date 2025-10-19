import request from "@/util/request.js";
/**
 * 加载所有岗位信息
 */
export function listAll(){
	return request.get('/interview/position/listAll')
}

/**
 * 生成面试记录与面试题
 */
export function genQuestion(positionId){
	return request.get('/interview/question/genQuestion',{
		positionId
	})
}