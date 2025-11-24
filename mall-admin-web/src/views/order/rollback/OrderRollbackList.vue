<template>
  <div class="order-rollback-list">
    <el-card>
      <div slot="header" class="clearfix">
        <span>订单回滚记录</span>
        <el-button style="float: right; padding: 3px 0" type="primary" @click="showAddDialog">
          <svg-icon icon-class="order-rollback" />
          手动触发回滚
        </el-button>
      </div>

      <el-form :model="listQuery" :inline="true">
        <el-form-item label="订单号">
          <el-input v-model="listQuery.orderSn" placeholder="请输入订单号" style="width: 200px" clearable />
        </el-form-item>
        <el-form-item label="回滚类型">
          <el-select v-model="listQuery.rollbackType" placeholder="请选择回滚类型" style="width: 150px" clearable>
            <el-option label="取消订单" value="0" />
            <el-option label="退款" value="1" />
            <el-option label="退货" value="2" />
            <el-option label="其他" value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="回滚状态">
          <el-select v-model="listQuery.status" placeholder="请选择回滚状态" style="width: 150px" clearable>
            <el-option label="待处理" value="0" />
            <el-option label="处理中" value="1" />
            <el-option label="处理成功" value="2" />
            <el-option label="处理失败" value="3" />
            <el-option label="已取消" value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作时间">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="yyyy-MM-dd"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="getList">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
          <el-button type="warning" @click="showRetryDialog" :disabled="!selectedRecords.length">重试失败任务</el-button>
          <el-button type="danger" @click="showCancelDialog" :disabled="!selectedRecords.length">取消回滚</el-button>
        </el-form-item>
      </el-form>

      <el-table v-loading="listLoading" :data="list" border fit highlight-current-row @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="40" />
        <el-table-column prop="id" label="回滚记录ID" width="120" />
        <el-table-column prop="orderSn" label="订单号" width="180" />
        <el-table-column prop="rollbackType" label="回滚类型" width="100">
          <template slot-scope="scope">
            <el-tag :type="getRollbackTypeTag(scope.row.rollbackType)">
              {{ getRollbackTypeText(scope.row.rollbackType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="回滚状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusTag(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="originalOrderStatus" label="原订单状态" width="100">
          <template slot-scope="scope">
            {{ getOrderStatusText(scope.row.originalOrderStatus) }}
          </template>
        </el-table-column>
        <el-table-column prop="targetOrderStatus" label="目标订单状态" width="100">
          <template slot-scope="scope">
            {{ getOrderStatusText(scope.row.targetOrderStatus) }}
          </template>
        </el-table-column>
        <el-table-column prop="rollbackAmount" label="回滚金额" width="120" formatter="currency" />
        <el-table-column prop="retryCount" label="重试次数" width="80" />
        <el-table-column prop="operator" label="操作人" width="100" />
        <el-table-column prop="createTime" label="创建时间" width="150" />
        <el-table-column prop="updateTime" label="更新时间" width="150" />
        <el-table-column prop="processMessage" label="处理信息" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="120" fixed="right">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" @click="viewDetail(scope.row)">
              <svg-icon icon-class="detail" />
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="totalCount>0" :total="totalCount" :page-num.sync="listQuery.pageNum" :page-row.sync="listQuery.pageRow" @pagination="getList" />
    </el-card>

    <!-- 手动回滚对话框 -->
    <el-dialog title="手动触发订单回滚" :visible.sync="addDialogVisible" width="600px" append-to-body :close-on-click-modal="false" @close="resetAddForm">
      <el-form :model="addForm" :rules="addRules" ref="addForm">
        <el-form-item label="订单号" prop="orderSn">
          <el-input v-model="addForm.orderSn" placeholder="请输入订单号" />
        </el-form-item>
        <el-form-item label="回滚类型" prop="rollbackType">
          <el-select v-model="addForm.rollbackType" placeholder="请选择回滚类型">
            <el-option label="取消订单" value="0" />
            <el-option label="退款" value="1" />
            <el-option label="退货" value="2" />
            <el-option label="其他" value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="回滚原因" prop="reason">
          <el-input v-model="addForm.reason" placeholder="请输入回滚原因" type="textarea" rows="3" />
        </el-form-item>
        <el-form-item label="自动重试">
          <el-switch v-model="addForm.autoRetry" />自动重试
        </el-form-item>
        <el-form-item v-if="addForm.autoRetry" label="最大重试次数" prop="maxRetryCount">
          <el-input-number v-model="addForm.maxRetryCount" :min="1" :max="10" :step="1" />
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveRollback" :loading="saveLoading">确认</el-button>
      </span>
    </el-dialog>

    <!-- 回滚详情对话框 -->
    <el-dialog title="订单回滚详情" :visible.sync="detailDialogVisible" width="800px" append-to-body :close-on-click-modal="false">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form :model="detailForm" label-width="120px" :disabled="true">
            <el-form-item label="回滚记录ID">
              {{ detailForm.id }}
            </el-form-item>
            <el-form-item label="订单号">
              {{ detailForm.orderSn }}
            </el-form-item>
            <el-form-item label="回滚类型">
              {{ getRollbackTypeText(detailForm.rollbackType) }}
            </el-form-item>
            <el-form-item label="回滚状态">
              <el-tag :type="getStatusTag(detailForm.status)">
                {{ getStatusText(detailForm.status) }}
              </el-tag>
            </el-form-item>
            <el-form-item label="原订单状态">
              {{ getOrderStatusText(detailForm.originalOrderStatus) }}
            </el-form-item>
            <el-form-item label="目标订单状态">
              {{ getOrderStatusText(detailForm.targetOrderStatus) }}
            </el-form-item>
            <el-form-item label="回滚金额">
              {{ detailForm.rollbackAmount | currency }}
            </el-form-item>
          </el-form>
        </el-col>
        <el-col :span="12">
          <el-form :model="detailForm" label-width="120px" :disabled="true">
            <el-form-item label="优惠券ID">
              {{ detailForm.couponId || '-' }}
            </el-form-item>
            <el-form-item label="使用积分">
              {{ detailForm.integration || '-' }}
            </el-form-item>
            <el-form-item label="获得积分">
              {{ detailForm.integrationToGain || '-' }}
            </el-form-item>
            <el-form-item label="重试次数">
              {{ detailForm.retryCount || 0 }}
            </el-form-item>
            <el-form-item label="操作人">
              {{ detailForm.operator || '-' }}
            </el-form-item>
            <el-form-item label="创建时间">
              {{ detailForm.createTime }}
            </el-form-item>
            <el-form-item label="更新时间">
              {{ detailForm.updateTime }}
            </el-form-item>
          </el-form>
        </el-col>
      </el-row>
      <el-divider />
      <el-form :model="detailForm" label-width="120px" :disabled="true">
        <el-form-item label="回滚原因">
          {{ detailForm.reason || '-' }}
        </el-form-item>
        <el-form-item label="处理信息">
          {{ detailForm.processMessage || '-' }}
        </el-form-item>
      </el-form>
      <el-divider />
      <el-table :data="detailForm.stockDetails" border fit size="mini">
        <el-table-column prop="skuId" label="SKU ID" width="100" />
        <el-table-column prop="skuName" label="商品名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="rollbackQuantity" label="回滚数量" width="100" />
        <el-table-column prop="stockBeforeRollback" label="回滚前库存" width="120" />
        <el-table-column prop="stockAfterRollback" label="回滚后库存" width="120" />
      </el-table>
      <span slot="footer" class="dialog-footer">
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </span>
    </el-dialog>

    <!-- 重试对话框 -->
    <el-dialog title="重试失败任务" :visible.sync="retryDialogVisible" width="400px" append-to-body :close-on-click-modal="false">
      <div>确定要重试选中的{{ selectedRecords.length }}个失败回滚任务吗？</div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="retryDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="retryRollback" :loading="retryLoading">确定重试</el-button>
      </span>
    </el-dialog>

    <!-- 取消对话框 -->
    <el-dialog title="取消回滚" :visible.sync="cancelDialogVisible" width="400px" append-to-body :close-on-click-modal="false">
      <div>确定要取消选中的{{ selectedRecords.length }}个回滚任务吗？</div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="cancelDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="cancelRollback" :loading="cancelLoading">确定取消</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script lang="ts">
import { Component, Vue, Watch } from 'vue-property-decorator'
import { listOrderRollback, createOrderRollback, retryOrderRollback, cancelOrderRollback } from '@/api/order/rollback'
import { Pagination } from '@/components/Pagination'

@Component({ components: { Pagination } })
export default class OrderRollbackList extends Vue {
  private listQuery = {
    pageNum: 1,
    pageRow: 20,
    orderSn: '',
    rollbackType: undefined,
    status: undefined,
    createTimeStart: '',
    createTimeEnd: ''
  }
  private dateRange: string[] = []
  private listLoading = false
  private list: any[] = []
  private totalCount = 0
  private addDialogVisible = false
  private saveLoading = false
  private addForm = {
    orderSn: '',
    rollbackType: 0,
    reason: '',
    autoRetry: false,
    maxRetryCount: 3
  }
  private addRules = {
    orderSn: [{ required: true, message: '请输入订单号', trigger: 'blur' }],
    rollbackType: [{ required: true, message: '请选择回滚类型', trigger: 'change' }],
    reason: [{ required: true, message: '请输入回滚原因', trigger: 'blur' }],
    maxRetryCount: [{ required: true, message: '请输入最大重试次数', trigger: 'blur' }]
  }
  private detailDialogVisible = false
  private detailForm: any = {}
  private retryDialogVisible = false
  private retryLoading = false
  private cancelDialogVisible = false
  private cancelLoading = false
  private selectedRecords: any[] = []

  @Watch('dateRange')
  onDateRangeChange(val: string[]) {
    if (val && val.length === 2) {
      this.listQuery.createTimeStart = val[0]
      this.listQuery.createTimeEnd = val[1]
    } else {
      this.listQuery.createTimeStart = ''
      this.listQuery.createTimeEnd = ''
    }
  }

  mounted() {
    this.getList()
  }

  getList() {
    this.listLoading = true
    listOrderRollback(this.listQuery).then(response => {
      this.list = response.data.list
      this.totalCount = response.data.totalCount
      this.listLoading = false
    })
  }

  resetQuery() {
    this.listQuery = {
      pageNum: 1,
      pageRow: 20,
      orderSn: '',
      rollbackType: undefined,
      status: undefined,
      createTimeStart: '',
      createTimeEnd: ''
    }
    this.dateRange = []
    this.getList()
  }

  showAddDialog() {
    this.addDialogVisible = true
  }

  resetAddForm() {
    this.addForm = {
      orderSn: '',
      rollbackType: 0,
      reason: '',
      autoRetry: false,
      maxRetryCount: 3
    }
    (this.$refs.addForm as any).resetFields()
  }

  saveRollback() {
    (this.$refs.addForm as any).validate((valid: boolean) => {
      if (valid) {
        this.saveLoading = true
        createOrderRollback(this.addForm).then(response => {
          this.$message.success('手动回滚已触发')
          this.addDialogVisible = false
          this.saveLoading = false
          this.getList()
        }).catch(() => {
          this.saveLoading = false
        })
      }
    })
  }

  viewDetail(row: any) {
    this.detailForm = row
    this.detailDialogVisible = true
  }

  handleSelectionChange(selection: any[]) {
    this.selectedRecords = selection
  }

  showRetryDialog() {
    this.retryDialogVisible = true
  }

  retryRollback() {
    this.retryLoading = true
    const recordIds = this.selectedRecords.map(record => record.id)
    retryOrderRollback(recordIds).then(response => {
      this.$message.success('重试任务已触发')
      this.retryDialogVisible = false
      this.retryLoading = false
      this.getList()
      this.selectedRecords = []
    }).catch(() => {
      this.retryLoading = false
    })
  }

  showCancelDialog() {
    this.cancelDialogVisible = true
  }

  cancelRollback() {
    this.cancelLoading = true
    const recordIds = this.selectedRecords.map(record => record.id)
    cancelOrderRollback(recordIds).then(response => {
      this.$message.success('回滚任务已取消')
      this.cancelDialogVisible = false
      this.cancelLoading = false
      this.getList()
      this.selectedRecords = []
    }).catch(() => {
      this.cancelLoading = false
    })
  }

  getRollbackTypeText(type: number) {
    const typeMap: any = {
      0: '取消订单',
      1: '退款',
      2: '退货',
      3: '其他'
    }
    return typeMap[type] || '未知'
  }

  getRollbackTypeTag(type: number) {
    const tagMap: any = {
      0: 'primary',
      1: 'success',
      2: 'warning',
      3: 'info'
    }
    return tagMap[type] || 'default'
  }

  getStatusText(status: number) {
    const statusMap: any = {
      0: '待处理',
      1: '处理中',
      2: '处理成功',
      3: '处理失败',
      4: '已取消'
    }
    return statusMap[status] || '未知'
  }

  getStatusTag(status: number) {
    const tagMap: any = {
      0: 'info',
      1: 'warning',
      2: 'success',
      3: 'danger',
      4: 'default'
    }
    return tagMap[status] || 'default'
  }

  getOrderStatusText(status: number) {
    if (status === undefined || status === null) {
      return '-'
    }
    const statusMap: any = {
      0: '待付款',
      1: '待发货',
      2: '已发货',
      3: '已完成',
      4: '已关闭',
      5: '无效订单'
    }
    return statusMap[status] || '未知'
  }
}
</script>

<style scoped>
.order-rollback-list {
  padding: 20px;
}
</style>
