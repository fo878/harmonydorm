// components/stat-card/index.js
Component({
  properties: {
    label: {
      type: String,
      value: ''
    },
    value: {
      type: [String, Number],
      value: ''
    },
    unit: {
      type: String,
      value: ''
    },
    color: {
      type: String,
      value: ''
    },
    bgColor: {
      type: String,
      value: ''
    }
  }
})
