import { defineStore } from 'pinia'

export const usePracticeStore = defineStore('practice', {
  state: () => ({
    // 当前练习（PracticeVO）
    current: null,
    // 最近一次练习结果（PracticeResultVO）
    result: null
  }),
  actions: {
    setCurrent(practice) {
      this.current = practice
    },
    setResult(result) {
      this.result = result
    },
    clearCurrent() {
      this.current = null
    },
    clearResult() {
      this.result = null
    },
    clear() {
      this.current = null
      this.result = null
    }
  }
})
