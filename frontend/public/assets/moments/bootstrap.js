import { mount } from './moments.js'

const momentSelector = '[data-moment]'
const mountedSelector = '[data-moment-mounted]'

const mountNewMoments = () => {
  document.querySelectorAll(`${momentSelector}:not(${mountedSelector})`).forEach((element) => {
    void mount(element)
  })
}

const destroyMomentTree = (node) => {
  if (!(node instanceof Element)) return
  const elements = [
    ...(node.matches(mountedSelector) ? [node] : []),
    ...node.querySelectorAll(mountedSelector),
  ]
  elements.forEach((element) => {
    element.__moment?.destroy?.()
  })
}

const observer = new MutationObserver((records) => {
  records.forEach((record) => {
    record.removedNodes.forEach(destroyMomentTree)
  })
  mountNewMoments()
})

observer.observe(document.getElementById('app'), { childList: true, subtree: true })
mountNewMoments()
