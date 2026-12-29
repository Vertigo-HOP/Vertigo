<script>
  import { Router, Route } from 'svelte-routing';
  import { token, userInfo } from './stores/AuthStore.js';

  // Components
  import Header from "./components/Header.svelte";
  import Sidebar from "./components/Sidebar.svelte";
  import Forbidden from "./components/Forbidden.svelte";
  import NotFound from "./components/NotFound.svelte";

  // Pages
  import Login from './pages/Login.svelte';
  import Dashboard from "./pages/Dashboard.svelte"
  import Equipment from "./pages/Equipment.svelte";
  import PackingLists from "./pages/PackingLists.svelte";
  import Users from "./pages/Users.svelte";

  // Styles
  import "./styles/global.css";
  import "./styles/colors.css";
  import "./styles/password.css";
  import "./styles/component.css";
  import "./styles/category.css";
  import "./styles/modal.css";
  import "./styles/error.css";
  import "./styles/availabilityBar.css";

</script>
<div class="layout-container">
  <Router>
    <Route path="/login">
      <Login />
    </Route>

    {#if $token}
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

          <Route path="/users">
            {#if $userInfo?.role === "ADMIN"}
              <Users/>
            {:else}
              <Forbidden/>
            {/if}
          </Route>

          <Route path="*">
            <NotFound />
          </Route>
        </main>
    </div>
    {:else}
      <Route path="/dashboard">
        <Forbidden />
      </Route>

      <Route path="/equipment">
        <Forbidden />
      </Route>

      <Route path="/packing-lists">
        <Forbidden />
      </Route>

      <Route path="/users">
        <Forbidden />
      </Route>

      <Route path="*">
        <NotFound />
      </Route>

    {/if}
  </Router>
</div>
