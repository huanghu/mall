import { Module, VuexModule, Mutation, Action } from 'vuex-module-decorators'
import { constantRoutes, asyncRoutes } from '@/router'

@Module({ name: 'permission', namespaced: true, stateFactory: true })
export default class Permission extends VuexModule {
  // 静态路由
  public constantRoutes: any[] = constantRoutes
  // 动态路由
  public asyncRoutes: any[] = []
  // 访问路由
  public accessedRoutes: any[] = []

  // 设置访问路由
  @Mutation
  public setAccessedRoutes(routes: any[]) {
    this.accessedRoutes = routes
  }

  // 生成访问路由
  @Action
  public generateRoutes(roles: string[]) {
    return new Promise((resolve: any) => {
      let accessedRoutes: any[] = []
      if (roles.includes('admin')) {
        // 管理员拥有所有权限
        accessedRoutes = asyncRoutes || []
      } else {
        // 其他角色根据权限过滤路由
        accessedRoutes = filterAsyncRoutes(asyncRoutes, roles)
      }
      this.setAccessedRoutes(accessedRoutes)
      resolve(accessedRoutes)
    })
  }
}

/**
 * 使用递归过滤异步路由表
 * @param routes 异步路由表
 * @param roles 角色列表
 */
function filterAsyncRoutes(routes: any[], roles: string[]): any[] {
  const res: any[] = []

  routes.forEach(route => {
    const tmp = { ...route }
    if (hasPermission(roles, tmp)) {
      if (tmp.children) {
        tmp.children = filterAsyncRoutes(tmp.children, roles)
      }
      res.push(tmp)
    }
  })

  return res
}

/**
 * 判断是否有权限访问路由
 * @param roles 角色列表
 * @param route 路由配置
 */
function hasPermission(roles: string[], route: any): boolean {
  if (route.meta && route.meta.roles) {
    return roles.some(role => route.meta.roles.includes(role))
  } else {
    // 默认没有设置权限的路由都可以访问
    return true
  }
}
