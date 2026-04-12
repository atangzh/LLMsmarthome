declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  const component: DefineComponent<{}, {}, any>
  export default component
}

declare module 'vue-router' {
  import { RouteLocationRaw, Router, RouteLocationNormalizedLoaded, NavigationFailure } from 'vue-router'
  
  export function useRouter(): Router
  export function useRoute(): RouteLocationNormalizedLoaded
  export function createRouter(options: any): Router
  export function createWebHistory(base?: string): any
  export function createWebHashHistory(base?: string): any
  
  export interface RouteLocationRaw {
    path?: string
    name?: string
    params?: Record<string, any>
    query?: Record<string, any>
    hash?: string
  }
  
  export interface Router {
    push(to: RouteLocationRaw | string): Promise<NavigationFailure | void>
    replace(to: RouteLocationRaw | string): Promise<NavigationFailure | void>
    go(delta: number): void
    back(): void
    forward(): void
  }
  
  export interface RouteLocationNormalizedLoaded {
    path: string
    name: string | null
    params: Record<string, string>
    query: Record<string, string>
    hash: string
    fullPath: string
    matched: any[]
    meta: Record<string, any>
  }
  
  export interface NavigationFailure {
    type: number
    from: RouteLocationNormalizedLoaded
    to: RouteLocationRaw
  }
}

declare module '@element-plus/icons-vue' {
  import { Component } from 'vue'
  
  export const Monitor: Component
  export const Microphone: Component
  export const SwitchButton: Component
  export const CircleCheck: Component
  export const VideoPlay: Component
  export const Lightbulb: Component
  export const WindPower: Component
  export const WaterCup: Component
  export const Sunny: Component
  export const DataLine: Component
  export const Lock: Component
  export const VideoCamera: Component
  export const Warning: Component
  export const View: Component
  export const Doorbell: Component
  export const Bell: Component
  export const Box: Component
  export const CoffeeCup: Component
  export const ToiletPaper: Component
  export const Bicycle: Component
  export const Mirror: Component
  export const Management: Component
  
  // 允许索引访问
  const icons: { [key: string]: Component }
  export default icons
}
