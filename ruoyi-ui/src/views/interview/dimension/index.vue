<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="岗位" prop="name">
        <!-- 岗位下拉列表 -->
        <el-select v-model="queryParams.positionId">
          <el-option
            v-for="item in positionOptions"
            :key="item.id"
            :label="item.name"
            :value="item.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="维度名称" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入维度名称"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['interview:dimension:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['interview:dimension:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['interview:dimension:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['interview:dimension:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="dimensionList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column type="index" width="5" align="center" />
      <el-table-column label="维度名称" align="center" prop="name" />
      <el-table-column label="维度描述" align="center" prop="description" />
      <el-table-column label="权重" align="center" prop="weight" />
      <el-table-column label="显示顺序" align="center" prop="sort" />
      <el-table-column label="是否启用" align="center" prop="status" >
        <template slot-scope="scope">
          <el-switch
            v-model="scope.row.status"
            active-color="#13ce66"
            inactive-color="#ff4949"
            active-value="0"
            inactive-value="1"
            @change="handleStatusChange(scope.row)">
          </el-switch>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['interview:dimension:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['interview:dimension:remove']"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改面试维度对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="所属岗位" prop="positionId">
          <el-select v-model="form.positionId" placeholder="请选择岗位">
            <el-option
              v-for="item in positionOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="维度名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入维度名称" />
        </el-form-item>
        <el-form-item label="维度描述" prop="description">
          <el-input v-model="form.description" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="权重" prop="weight">
          <el-input-number v-model="form.weight" :precision="1" :step="0.1" :max="1" :min="0"></el-input-number>
        </el-form-item>
        <el-form-item label="显示顺序" prop="sort">
          <el-input-number v-model="form.sort" :precision="0" :step="1" :min="0"></el-input-number>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入内容" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listDimension, getDimension, delDimension, addDimension, updateDimension, changeStatus } from "@/api/interview/dimension"
import { listAllPostion } from "@/api/interview/position"

export default {
  name: "Dimension",
  data() {
    return {
      // 默认的岗位编号
      defaultPositionId: undefined,
      // 岗位列表
      positionOptions: [],
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 面试维度表格数据
      dimensionList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        positionId: undefined,
        pageNum: 1,
        pageSize: 10,
        name: null,
        status: null,
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        positionId: [
          { required: true, message: "关联岗位ID不能为空", trigger: "blur" }
        ],
        name: [
          { required: true, message: "维度名称不能为空", trigger: "blur" }
        ],
      }
    }
  },
  created() {
    // 获取到岗位id
    const positionId = this.$route.params && this.$route.params.positionId
    // 把岗位id缓存到defaultPositionId中，并且给查询参数赋值
    this.defaultPositionId = parseInt(positionId);
    this.queryParams.positionId = this.defaultPositionId;
    this.getPositions()
    this.getList()
  },
  methods: {
    // 状态的切换
    handleStatusChange(row){
      var params = {
        id: row.id,
        status: row.status
      }
      changeStatus(params).then(res => {
        this.getList()
      })

    },
    getPositions(){
      listAllPostion().then(res => {
        this.positionOptions = res.data;
      })
    },
    /** 查询面试维度列表 */
    getList() {
      this.loading = true
      listDimension(this.queryParams).then(response => {
        this.dimensionList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    // 取消按钮
    cancel() {
      this.open = false
      this.reset()
    },
    // 表单重置
    reset() {
      this.form = {
        id: null,
        positionId: null,
        name: null,
        description: null,
        weight: null,
        sort: null,
        status: null,
        createBy: null,
        createTime: null,
        updateBy: null,
        updateTime: null,
        remark: null
      }
      this.resetForm("form")
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm")
      this.handleQuery()
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset()
      // 优先用 defaultPositionId，没有则用岗位列表第一个岗位ID
      if (this.defaultPositionId) {
        this.form.positionId = this.defaultPositionId
      } else if (this.positionOptions.length > 0) {
        this.form.positionId = this.positionOptions[0].id
      }
      this.open = true
      this.title = "添加面试维度"
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids
      getDimension(id).then(response => {
        this.form = response.data
        this.open = true
        this.title = "修改面试维度"
      })
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateDimension(this.form).then(response => {
              this.$modal.msgSuccess("修改成功")
              this.open = false
              this.getList()
            })
          } else {
            addDimension(this.form).then(response => {
              this.$modal.msgSuccess("新增成功")
              this.open = false
              this.getList()
            })
          }
        }
      })
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids
      this.$modal.confirm('是否确认删除面试维度编号为"' + ids + '"的数据项？').then(function() {
        return delDimension(ids)
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess("删除成功")
      }).catch(() => {})
    },
    /** 导出按钮操作 */
    handleExport() {
      this.download('interview/dimension/export', {
        ...this.queryParams
      }, `dimension_${new Date().getTime()}.xlsx`)
    }
  }
}
</script>
