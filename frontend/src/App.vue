<template>
  <header class="top">
    <h1>Carpintería Yepeto</h1>
    <nav>
      <RouterLink to="/">Catálogo</RouterLink>
    </nav>
  </header>
  <main class="contenido">
    <RouterView />
  </main>
</template>

<style>
body { margin: 0; font-family: system-ui, sans-serif; background: #f5f5f5; color: #222; }
.top { display: flex; align-items: center; gap: 2rem; padding: 1rem 2rem; background: #5b3a1e; color: #fff; }
.top h1 { margin: 0; font-size: 1.4rem; }
.top a { color: #fff; text-decoration: none; }
.contenido { max-width: 1100px; margin: 0 auto; padding: 1.5rem; }
</style>