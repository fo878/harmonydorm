// components/record-list/index.js
const format = require('../../utils/format.js')

Component({
  properties: {
    records: {
      type: Array,
      value: []
    }
  },

  observers: {
    'records': function(records) {
      // 处理记录数据，添加格式化字段
      const processedRecords = (records || []).map(record => ({
        ...record,
        relativeDate: format.formatRelativeTime(record.deductionDate),
        categoryColor: format.getCategoryColor(record.category || '内务卫生'),
        pointsColor: record.points > 5 ? '#F56C6C' : '#E6A23C'
      }))
      this.setData({ processedRecords })
    }
  },

  data: {
    processedRecords: []
  }
})
