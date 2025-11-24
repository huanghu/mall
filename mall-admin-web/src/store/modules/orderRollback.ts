import { Module, VuexModule, Mutation, Action } from 'vuex-module-decorators'
import { listOrderRollback, getOrderRollback, createOrderRollback, retryOrderRollback, cancelOrderRollback } from '@/api/order/rollback'

@Module({ name: 'orderRollback', namespaced: true, stateFactory: true })
export default class OrderRollback extends VuexModule {
  // 订单回滚记录列表
  public list: any[] = []
  // 列表加载状态
  public listLoading: boolean = false
  // 总记录数
  public totalCount: number = 0
  // 当前页
  public pageNum: number = 1
  // 每页大小
  public pageRow: number = 20
  // 查询条件
  public searchParams: any = {
    orderSn: '',
    rollbackType: undefined,
    status: undefined,
    createTimeStart: '',
    createTimeEnd: ''
  }
  // 选中的回滚记录
  public selectedRecords: any[] = []
  // 回滚记录详情
  public detail: any = {}
  // 详情加载状态
  public detailLoading: boolean = false
  // 保存加载状态
  public saveLoading: boolean = false
  // 重试加载状态
  public retryLoading: boolean = false
  // 取消加载状态
  public cancelLoading: boolean = false

  // 设置列表加载状态
  @Mutation
  public setListLoading(loading: boolean) {
    this.listLoading = loading
  }

  // 设置总记录数
  @Mutation
  public setTotalCount(totalCount: number) {
    this.totalCount = totalCount
  }

  // 设置当前页
  @Mutation
  public setPageNum(pageNum: number) {
    this.pageNum = pageNum
  }

  // 设置每页大小
  @Mutation
  public setPageRow(pageRow: number) {
    this.pageRow = pageRow
  }

  // 设置查询条件
  @Mutation
  public setSearchParams(params: any) {
    this.searchParams = { ...this.searchParams, ...params }
  }

  // 设置选中的回滚记录
  @Mutation
  public setSelectedRecords(records: any[]) {
    this.selectedRecords = records
  }

  // 设置详情加载状态
  @Mutation
  public setDetailLoading(loading: boolean) {
    this.detailLoading = loading
  }

  // 设置回滚记录详情
  @Mutation
  public setDetail(detail: any) {
    this.detail = detail
  }

  // 设置保存加载状态
  @Mutation
  public setSaveLoading(loading: boolean) {
    this.saveLoading = loading
  }

  // 设置重试加载状态
  @Mutation
  public setRetryLoading(loading: boolean) {
    this.retryLoading = loading
  }

  // 设置取消加载状态
  @Mutation
  public setCancelLoading(loading: boolean) {
    this.cancelLoading = loading
  }

  // 获取订单回滚记录列表
  @Action
  public async fetchList() {
    this.setListLoading(true)
    try {
      const params = {
        pageNum: this.pageNum,
        pageRow: this.pageRow,
        ...this.searchParams
      }
      const response = await listOrderRollback(params)
      this.context.commit('list', response.data.list)
      this.setTotalCount(response.data.totalCount)
    } catch (error) {
      console.error('获取订单回滚记录列表失败:', error)
    } finally {
      this.setListLoading(false)
    }
  }

  // 获取订单回滚记录详情
  @Action
  public async fetchDetail(id: number) {
    this.setDetailLoading(true)
    try {
      const response = await getOrderRollback(id)
      this.setDetail(response.data)
    } catch (error) {
      console.error('获取订单回滚记录详情失败:', error)
    } finally {
      this.setDetailLoading(false)
    }
  }

  // 创建订单回滚记录
  @Action
  public async createRollback(data: any) {
    this.setSaveLoading(true)
    try {
      await createOrderRollback(data)
      this.context.commit('message/success', '手动回滚已触发', { root: true })
      return true
    } catch (error) {
      console.error('创建订单回滚记录失败:', error)
      this.context.commit('message/error', '手动回滚触发失败', { root: true })
      return false
    } finally {
      this.setSaveLoading(false)
    }
  }

  // 重试订单回滚
  @Action
  public async retryRollback(recordIds: number[]) {
    this.setRetryLoading(true)
    try {
      await retryOrderRollback(recordIds)
      this.context.commit('message/success', '重试任务已触发', { root: true })
      this.setSelectedRecords([])
      return true
    } catch (error) {
      console.error('重试订单回滚失败:', error)
      this.context.commit('message/error', '重试任务触发失败', { root: true })
      return false
    } finally {
      this.setRetryLoading(false)
    }
  }

  // 取消订单回滚
  @Action
  public async cancelRollback(recordIds: number[]) {
    this.setCancelLoading(true)
    try {
      await cancelOrderRollback(recordIds)
      this.context.commit('message/success', '回滚任务已取消', { root: true })
      this.setSelectedRecords([])
      return true
    } catch (error) {
      console.error('取消订单回滚失败:', error)
      this.context.commit('message/error', '取消回滚任务失败', { root: true })
      return false
    } finally {
      this.setCancelLoading(false)
    }
  }

  // 重置查询条件
  @Mutation
  public resetSearchParams() {
    this.searchParams = {
      orderSn: '',
      rollbackType: undefined,
      status: undefined,
      createTimeStart: '',
      createTimeEnd: ''
    }
    this.setPageNum(1)
  }

  // 重置详情
  @Mutation
  public resetDetail() {
    this.detail = {}
  }

  // 获取回滚类型文本
  get rollbackTypeText(): (type: number) => string {
    return (type: number) => {
      const typeMap: any = {
        0: '取消订单',
        1: '退款',
        2: '退货',
        3: '其他'
      }
      return typeMap[type] || '未知'
    }
  }

  // 获取回滚类型标签
  get rollbackTypeTag(): (type: number) => string {
    return (type: number) => {
      const tagMap: any = {
        0: 'primary',
        1: 'success',
        2: 'warning',
        3: 'info'
      }
      return tagMap[type] || 'default'
    }
  }

  // 获取状态文本
  get statusText(): (status: number) => string {
    return (status: number) => {
      const statusMap: any = {
        0: '待处理',
        1: '处理中',
        2: '处理成功',
        3: '处理失败',
        4: '已取消'
      }
      return statusMap[status] || '未知'
    }
  }

  // 获取状态标签
  get statusTag(): (status: number) => string {
    return (status: number) => {
      const tagMap: any = {
        0: 'info',
        1: 'warning',
        2: 'success',
        3: 'danger',
        4: 'default'
      }
      return tagMap[status] || 'default'
    }
  }

  // 获取订单状态文本
  get orderStatusText(): (status: number) => string {
    return (status: number) => {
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
}
