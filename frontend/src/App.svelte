<script>
  import { Router, Route, } from 'svelte-routing';

  // Components
  import Header from "./components/Header.svelte";
  import Sidebar from "./components/Sidebar.svelte";

  // Pages
  import Login from './pages/Login.svelte';
  import Dashboard from "./pages/Dashboard.svelte"
  import Equipment from "./pages/Equipment.svelte";
  import PackingLists from "./pages/PackingLists.svelte";
</script>

<!-- TEST -->

<div class="layout-container">
  <Router>
    <Sidebar />

    <div class="main-content">
      <Header />

      <main>
        <Route path="/login">
          <Login />
        </Route>

        <Route path="/dashboard">
          <Dashboard />
        </Route>

        <Route path="/equipment">
          <Equipment />
        </Route>

        <Route path="/packing-lists">
          <PackingLists />
        </Route>
      </main>
    </div>
  </Router>
</div>

<!--
<div class="layout-container">
  <Router>
    {#if $user}
      <Sidebar />

      <div class="main-content">
        <Header />

        <main>
          <Route path="/dashboard">
            <Dashboard />
          </Route>

          <Route path="/equipment">
            <Equipment />
          </Route>

          <Route path="/packing-lists">
            <PackingLists />
          </Route>
        </main>
      </div>
    {:else}
      <Route path="/login">
        <Login />
      </Route>
    {/if}
  </Router>
</div>

-->

<!--
<Login />
-->

<style>
  .layout-container {
    display: flex;
    min-height: 100vh;
    width: 100%;
  }

  .main-content {
    display: flex;
    flex-direction: column;
    flex: 1;
    min-width: 0;
  }

  main {
    flex: 1;
    padding: 24px;
  }
</style>