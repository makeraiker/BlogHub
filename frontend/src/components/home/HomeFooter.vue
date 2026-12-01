<template>
  <footer class="home-footer">
    <div class="footer-inner">
      <div class="footer-brand">
        <span class="brand-mark">B</span>
        <span>BlogHub</span>
      </div>

      <p class="footer-slogan">分享值得传播的想法</p>

      <p class="copyright">© 2026 BlogHub. 保留所有权利。</p>
    </div>
  </footer>
</template>

<style scoped>
.home-footer {
  background: #0b1f3a;
  color: rgba(255, 255, 255, 0.75);
}

.footer-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 24px;
  text-align: center;
}

/* 品牌行 */
.footer-brand {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  font-size: 17px;
  font-weight: 600;
  color: #fff;
}

.brand-mark {
  width: 28px;
  height: 28px;
  border-radius: 6px;
  display: grid;
  place-items: center;
  font-size: 14px;
  font-weight: 700;
  color: #fff;
  background: rgba(255, 255, 255, 0.14);
}

.footer-slogan {
  margin: 10px 0 20px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
}

.copyright {
  margin: 0;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.4);
}
</style>
