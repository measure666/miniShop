<template>
  <main class="auth-page">
    <section class="auth-card">
      <div class="cover">
        <div class="brand"><img src="/mark.svg" alt="">MiniShop</div>
        <img class="cover-art" src="/checklist.svg" alt="">
        <div class="cover-caption">
          <h2>让每件小事都有着落</h2>
          <p>记下待办，留住每一次完成的快乐。</p>
        </div>
      </div>
      <div class="auth-content">
        <div class="auth-form">
          <slot />
        </div>
      </div>
    </section>
  </main>
</template>

<style scoped>
.auth-page {
  min-height: 100vh;
  min-height: 100svh;
  display: grid;
  place-items: center;
  padding: 36px;
  background: radial-gradient(ellipse at 2% 12%, #ecebff, transparent 50%),
    radial-gradient(ellipse at 99% 91%, #edeafb, transparent 54%), #f6f7fc;
}
.auth-card {
  background: white; width: min(100%, 1030px); min-height: 628px; border-radius: 28px;
  display: grid; grid-template-columns: 49% 51%; padding: 12px;
  box-shadow: 0 20px 65px #39316312, 0 2px 8px #39316305;
}
.cover {
  border-radius: 20px; display: flex; flex-direction: column; justify-content: space-between;
  min-width: 0; padding: 28px 0 44px; overflow: hidden;
  background: linear-gradient(155deg, #f0eeff, #e4e3ff 64%, #e9e8ff);
}
.brand { margin-left: 30px; }
.cover-art { width: 100%; margin: 12px 0 6px; }
.cover-caption { text-align: center; padding-inline: 10px; }
.cover-caption h2 { font-size: 23px; letter-spacing: 1px; }
.cover-caption p { color: var(--secondary); margin-top: 9px; letter-spacing: .4px; }
.auth-content { display: grid; place-items: center; padding: 38px 10%; }
.auth-form { width: min(100%, 360px); min-width: 0; }
.auth-form :deep(h1) { font-size: 30px; }
.auth-form :deep(.intro) { color: var(--secondary); margin: 9px 0 30px; }
.auth-form :deep(.auth-submit) { width: 100%; height: 46px; font-size: 16px; margin-top: 5px; }
.auth-form :deep(.switch-page) { margin-top: 24px; color: var(--secondary); text-align: center; }
.auth-form :deep(.switch-page a) { margin-left: 7px; font-weight: 650; color: var(--accent); }
.auth-form :deep(.switch-page a:hover) { text-decoration: underline; }
@media (max-width: 920px) {
  .auth-page { padding: 20px; }
  .auth-card { grid-template-columns: 43% 57%; }
  .auth-content { padding-inline: 8%; }
}
@media (max-width: 740px) {
  .auth-page { padding: 16px; }
  .auth-card { display: block; width: min(100%, 456px); min-height: auto; padding: 8px; border-radius: 22px; }
  .cover { height: 105px; padding: 0; border-radius: 16px; position: relative; justify-content: center; }
  .brand { margin-left: 18px; }
  .cover-art { width: min(150px, 48%); position: absolute; right: -4px; bottom: -15px; }
  .cover-caption { display: none; }
  .auth-content { padding: 24px 6% 22px; }
  .auth-form :deep(h1) { font-size: 24px; }
  .auth-form :deep(.intro) { margin: 6px 0 20px; }
}
</style>
