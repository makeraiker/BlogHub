<template>
  <footer class="home-footer closing">
    <div class="footer-inner content-wrap wrap">
      <div class="footer-top">
        <div class="footer-intro">
          <RouterLink class="footer-brand" to="/home" aria-label="BlogHub 首页">
            <span class="brand-mark" aria-hidden="true" />
            <span>BlogHub</span>
          </RouterLink>
          <p class="footer-description">软件开发与技术写作博客。<br />阅读实践，也记录自己的经验。</p>
        </div>

        <nav class="footer-nav" aria-label="页脚导航">
          <div class="footer-column">
            <h3>阅读</h3>
            <RouterLink to="/home">首页</RouterLink>
            <RouterLink :to="{ name: 'home', hash: '#articles' }">全部文章</RouterLink>
          </div>
          <div class="footer-column">
            <h3>创作</h3>
            <RouterLink to="/post/create">写文章</RouterLink>
            <RouterLink to="/profile">个人主页</RouterLink>
          </div>
        </nav>
      </div>

      <div class="footer-bottom">
        <span>© {{ year }} BlogHub</span>
        <span>为开发者而写</span>
      </div>
    </div>
  </footer>
</template>

<script setup lang="ts">
const year = new Date().getFullYear()
</script>

<style scoped>
.home-footer {
  color: var(--p-inv-ink);
  background: var(--p-inv-bg);
}

.footer-inner {
  padding-block: 64px 24px;
}

.footer-top {
  display: flex;
  justify-content: space-between;
  gap: 64px;
  padding-bottom: 64px;
}

.footer-brand {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  min-height: 44px;
  font-size: 24px;
  font-weight: 500;
  letter-spacing: -0.035em;
}

.brand-mark {
  position: relative;
  width: 32px;
  height: 32px;
  border: 1px solid rgba(223, 222, 219, 0.32);
  border-radius: 50%;
}

.brand-mark::before {
  content: '';
  position: absolute;
  inset: 6px;
  border: 2px solid var(--p-inv-ink);
  border-right-color: transparent;
  border-bottom-color: transparent;
  border-radius: 50%;
  transform: rotate(45deg);
}

.footer-description {
  margin-top: 16px;
  color: var(--p-inv-muted);
  font-size: 15px;
  line-height: 1.8;
}

.footer-nav {
  display: flex;
  gap: 80px;
}

.footer-column {
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-width: 96px;
}

.footer-column h3 {
  margin-bottom: 4px;
  color: var(--p-inv-muted);
  font-family: var(--font-text);
  font-size: 13px;
  font-weight: 500;
  letter-spacing: 0;
}

.footer-column a {
  position: relative;
  align-self: flex-start;
  min-height: 32px;
  color: var(--p-inv-ink);
  font-size: 15px;
}

.footer-column a::after {
  content: '';
  position: absolute;
  right: 0;
  bottom: 2px;
  left: 0;
  height: 1px;
  background: currentColor;
  transform: scaleX(0);
  transform-origin: right;
  transition: transform 150ms var(--ease);
}

.footer-column a:hover::after {
  transform: scaleX(1);
  transform-origin: left;
}

.footer-bottom {
  display: flex;
  justify-content: space-between;
  gap: 24px;
  padding-top: 24px;
  color: var(--p-inv-muted);
  border-top: 1px solid rgba(223, 222, 219, 0.16);
  font-size: 13px;
}

@media (max-width: 639px) {
  .footer-inner {
    padding-top: 48px;
  }

  .footer-top {
    flex-direction: column;
    gap: 40px;
    padding-bottom: 48px;
  }

  .footer-nav {
    gap: 64px;
  }

  .footer-bottom {
    flex-direction: column;
    gap: 8px;
  }
}
</style>
