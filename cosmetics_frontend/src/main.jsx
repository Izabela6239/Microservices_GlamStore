import React, { useEffect, useMemo, useState } from "react";
import { createRoot } from "react-dom/client";
import "./styles.css";

const API_BASE = "http://localhost:8080";
const FALLBACK_IMAGE_URL = "https://media.tenor.com/La8Sp--h8WUAAAAe/restock-restocking.png";

const roleLabels = {
  CLIENT: "Client",
  ANGAJAT: "Angajat",
  MANAGER: "Manager",
  ADMIN: "Administrator",
  ADMINISTRATOR: "Administrator",
};

function decodeJwt(token) {
  try {
    const payload = token.split(".")[1];
    const json = atob(payload.replace(/-/g, "+").replace(/_/g, "/"));
    return JSON.parse(decodeURIComponent(escape(json)));
  } catch {
    return {};
  }
}

function normalizeRole(role) {
  if (!role) return "CLIENT";
  return role === "ADMINISTRATOR" ? "ADMIN" : role;
}

async function request(path, { method = "GET", token, body } = {}) {
  const response = await fetch(`${API_BASE}${path}`, {
    method,
    headers: {
      "Content-Type": "application/json",
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
    },
    body: body === undefined ? undefined : JSON.stringify(body),
  });

  if (response.status === 204) return null;
  const text = await response.text();
  const data = text ? JSON.parse(text) : null;
  if (!response.ok) {
    const message = data?.message || data?.error || `Request esuat (${response.status})`;
    throw new Error(message);
  }
  return data;
}

function App() {
  const [token, setToken] = useState(localStorage.getItem("glamstore.token") || "");
  const [notice, setNotice] = useState("");
  const claims = useMemo(() => decodeJwt(token), [token]);
  const role = normalizeRole(claims.role);
  const isLoggedIn = Boolean(token);
  const isAdmin = role === "ADMIN";
  const isManager = role === "MANAGER";
  const isEmployee = role === "ANGAJAT";

  const onLogin = (newToken) => {
    localStorage.setItem("glamstore.token", newToken);
    setToken(newToken);
    setNotice("");
  };

  const logout = () => {
    localStorage.removeItem("glamstore.token");
    setToken("");
  };

  if (!isLoggedIn) {
    return <LoginPage onLogin={onLogin} />;
  }

  return (
    <div className="app">
      <aside className="sidebar">
        <div>
          <div className="brand">GlamStore</div>
          <div className="muted">Consola operationala</div>
        </div>
        <div className="identity">
          <strong>{claims.sub || "utilizator"}</strong>
          <span>{roleLabels[role] || role}</span>
          {claims.storeId ? <span>Magazin #{claims.storeId}</span> : null}
        </div>
        <button className="secondary full" onClick={logout}>Iesire</button>
      </aside>
      <main className="workspace">
        {notice ? <div className="notice">{notice}</div> : null}
        {isAdmin ? (
          <Section title="Utilizatori" subtitle="Operatii administrative pe identity">
            <UsersPanel token={token} currentUsername={claims.sub} onNotice={setNotice} />
          </Section>
        ) : (
          <>
            <Section title="Catalog public" subtitle="Produse, cautare si imagini">
              <CatalogBrowser token={token} canManage={isManager} onNotice={setNotice} />
            </Section>
            <Section title="Magazine si inventar" subtitle="Disponibilitate, stocuri si magazine">
              <InventoryPanel token={token} canManage={isManager} canEditStock={isEmployee} lockedToEmployeeStore={isEmployee} userStoreId={claims.storeId} onNotice={setNotice} />
            </Section>
            {isEmployee ? (
              <Section title="Vanzari" subtitle="Checkout cu snapshot al produselor si istoric">
                <SalesPanel token={token} userStoreId={claims.storeId} lockedToEmployeeStore onNotice={setNotice} />
              </Section>
            ) : null}
          </>
        )}
      </main>
    </div>
  );
}

function Section({ title, subtitle, children }) {
  return (
    <section className="section">
      <div className="sectionHeader">
        <div>
          <h2>{title}</h2>
          <p>{subtitle}</p>
        </div>
      </div>
      {children}
    </section>
  );
}

function LoginPage({ onLogin }) {
  const [mode, setMode] = useState("login");
  const [form, setForm] = useState({ username: "", parola: "", password: "", role: "CLIENT", idMagazinLucru: 1 });
  const [error, setError] = useState("");

  const submit = async (event) => {
    event.preventDefault();
    setError("");
    try {
      if (mode === "login") {
        const data = await request("/api/auth/login", {
          method: "POST",
          body: { username: form.username, password: form.password },
        });
        onLogin(data.token);
        return;
      }

      const path = mode === "employee" ? "/api/users/register-employee" : "/api/users/register";
      const body = mode === "employee"
        ? { username: form.username, parola: form.parola, idMagazinLucru: Number(form.idMagazinLucru) }
        : { username: form.username, parola: form.parola, role: form.role };
      await request(path, { method: "POST", body });
      setMode("login");
      setForm((current) => ({ ...current, password: "", parola: "" }));
      setError("Cont creat. Te poti autentifica.");
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="loginShell">
      <form className="loginPanel" onSubmit={submit}>
        <div>
          <h1>GlamStore</h1>
          <p>Autentificare pentru lantul de magazine cosmetice</p>
        </div>
        <div className="segmented">
          <button type="button" className={mode === "login" ? "active" : ""} onClick={() => setMode("login")}>Login</button>
          <button type="button" className={mode === "register" ? "active" : ""} onClick={() => setMode("register")}>Client/Manager</button>
          <button type="button" className={mode === "employee" ? "active" : ""} onClick={() => setMode("employee")}>Angajat</button>
        </div>
        <Field label="Username" value={form.username} onChange={(username) => setForm({ ...form, username })} />
        {mode === "login" ? (
          <Field label="Parola" type="password" value={form.password} onChange={(password) => setForm({ ...form, password })} />
        ) : (
          <Field label="Parola" type="password" value={form.parola} onChange={(parola) => setForm({ ...form, parola })} />
        )}
        {mode === "register" ? (
          <label className="field">
            <span>Rol</span>
            <select value={form.role} onChange={(event) => setForm({ ...form, role: event.target.value })}>
              <option value="CLIENT">Client</option>
              <option value="MANAGER">Manager</option>
              <option value="ADMIN">Administrator</option>
            </select>
          </label>
        ) : null}
        {mode === "employee" ? (
          <Field label="Id magazin lucru" type="number" value={form.idMagazinLucru} onChange={(idMagazinLucru) => setForm({ ...form, idMagazinLucru })} />
        ) : null}
        {error ? <div className={error.includes("creat") ? "success" : "error"}>{error}</div> : null}
        <button className="primary" type="submit">{mode === "login" ? "Autentificare" : "Creare cont"}</button>
      </form>
    </div>
  );
}

function Field({ label, value, onChange, type = "text", placeholder = "" }) {
  return (
    <label className="field">
      <span>{label}</span>
      <input type={type} value={value ?? ""} placeholder={placeholder} onChange={(event) => onChange(event.target.value)} />
    </label>
  );
}

function CatalogBrowser({ token, canManage, onNotice }) {
  const [products, setProducts] = useState([]);
  const [stores, setStores] = useState([]);
  const [filters, setFilters] = useState({ denumire: "", producator: "", pretMinim: "", pretMaxim: "", sortare: "DENUMIRE_ASC" });
  const [editing, setEditing] = useState(null);
  const [productForm, setProductForm] = useState(blankProduct());
  const [productFormError, setProductFormError] = useState("");
  const [productStoreEntries, setProductStoreEntries] = useState([]);

  const load = async () => {
    const query = new URLSearchParams();
    Object.entries(filters).forEach(([key, value]) => {
      if (value !== "") query.set(key, value);
    });
    setProducts(await request(`/api/catalog/produse?${query.toString()}`));
  };

  const loadStores = async () => {
    if (!canManage) return;
    const data = await request("/api/inventory/public/magazine");
    setStores(data);
    if (!productForm.idMagazin && data[0]) {
      setProductForm((current) => ({ ...current, idMagazin: data[0].idMagazin }));
    }
  };

  const loadProductStores = async (idProdus) => {
    const data = await request(`/api/inventory/public/produse/${idProdus}/magazine`);
    setProductStoreEntries(data);
  };

  useEffect(() => { load().catch((err) => onNotice(err.message)); }, []);
  useEffect(() => { loadStores().catch((err) => onNotice(err.message)); }, [canManage]);

  const saveProduct = async (event) => {
    event.preventDefault();
    setProductFormError("");
    const validationError = validateProductForm(productForm, Boolean(editing));
    if (validationError) {
      setProductFormError(validationError);
      return;
    }
    const body = normalizeProduct(productForm);
    if (editing) {
      try {
        await request(`/api/manager/catalog/produse/${editing}`, { method: "PUT", token, body });
        if (productForm.idMagazin) {
          await request(`/api/inventory/magazine/${productForm.idMagazin}/stocuri`, {
            method: "PUT",
            token,
            body: {
              idProdus: editing,
              cantitate: Number(productForm.cantitateInitiala),
            },
          });
        }
        onNotice(productForm.idMagazin ? "Produs actualizat si asociat magazinului selectat." : "Produs actualizat.");
      } catch (err) {
        setProductFormError(err.message);
        return;
      }
    } else {
      if (!productForm.idMagazin) {
        setProductFormError("Selecteaza magazinul in care adaugi produsul.");
        return;
      }
      try {
        const createdProduct = await request("/api/manager/catalog/produse", { method: "POST", token, body });
        await request(`/api/inventory/magazine/${productForm.idMagazin}/stocuri`, {
          method: "PUT",
          token,
          body: {
            idProdus: createdProduct.idProdus,
            cantitate: Number(productForm.cantitateInitiala || 0),
          },
        });
        onNotice("Produs adaugat in catalog si asociat magazinului selectat.");
      } catch (err) {
        setProductFormError(err.message);
        return;
      }
    }
    setEditing(null);
    setProductForm(blankProduct());
    setProductStoreEntries([]);
    await load();
  };

  const editProduct = (product) => {
    setEditing(product.idProdus);
    setProductFormError("");
    setProductStoreEntries([]);
    setProductForm({
      denumire: product.denumire,
      producator: product.producator,
      pretAchizitie: product.pretAchizitie,
      pretVanzare: product.pretVanzare,
      descriere: product.descriere || "",
      imageUrl: product.imagini?.[0]?.urlImagine || "",
      imageAlt: product.imagini?.[0]?.descriereAlternativa || "",
      idMagazin: "",
      cantitateInitiala: "",
    });
    loadProductStores(product.idProdus).catch((err) => setProductFormError(err.message));
  };

  const cancelProductEdit = () => {
    setEditing(null);
    setProductFormError("");
    setProductStoreEntries([]);
    setProductForm({
      ...blankProduct(),
      idMagazin: stores[0]?.idMagazin || "",
    });
  };

  const deleteProduct = async (idProdus) => {
    await request(`/api/manager/catalog/produse/${idProdus}`, { method: "DELETE", token });
    onNotice("Produs sters.");
    await load();
  };

  return (
    <div className={`grid ${canManage ? "two" : ""}`}>
      <div className="panel">
        <div className="toolbar salesHistoryToolbar">
          <Field label="Denumire" value={filters.denumire} onChange={(denumire) => setFilters({ ...filters, denumire })} />
          <Field label="Producator" value={filters.producator} onChange={(producator) => setFilters({ ...filters, producator })} />
          <Field label="Pret min" type="number" value={filters.pretMinim} onChange={(pretMinim) => setFilters({ ...filters, pretMinim })} />
          <Field label="Pret max" type="number" value={filters.pretMaxim} onChange={(pretMaxim) => setFilters({ ...filters, pretMaxim })} />
          <label className="field">
            <span>Sortare</span>
            <select value={filters.sortare} onChange={(event) => setFilters({ ...filters, sortare: event.target.value })}>
              <option value="DENUMIRE_ASC">Denumire</option>
              <option value="PRET_ASC">Pret crescator</option>
              <option value="PRET_DESC">Pret descrescator</option>
            </select>
          </label>
          <button className="primary compact" onClick={load}>Filtrare</button>
        </div>
        <div className="tableWrap">
          <table>
            <thead>
              <tr><th>Imagine</th><th>Produs</th><th>Producator</th><th>Pret</th>{canManage ? <th>Actiuni</th> : null}</tr>
            </thead>
            <tbody>
              {products.map((product) => (
                <tr key={product.idProdus}>
                  <td><ProductImage product={product} /></td>
                  <td><strong>{product.denumire}</strong><small>{product.descriere}</small></td>
                  <td>{product.producator}</td>
                  <td>{money(product.pretVanzare)}</td>
                  {canManage ? (
                    <td className="actions">
                      <button className="secondary compact" onClick={() => editProduct(product)}>Editare</button>
                      <button className="danger compact" onClick={() => deleteProduct(product.idProdus)}>Stergere</button>
                    </td>
                  ) : null}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
      {canManage ? (
        <div className="panel stack">
          <h3>{editing ? "Actualizare produs" : "Adaugare produs"}</h3>
          <form className="formGrid" onSubmit={saveProduct}>
            {productFormError ? <div className="error formMessage">{productFormError}</div> : null}
            <Field label="Denumire" value={productForm.denumire} onChange={(denumire) => setProductForm({ ...productForm, denumire })} />
            <Field label="Producator" value={productForm.producator} onChange={(producator) => setProductForm({ ...productForm, producator })} />
            <Field label="Pret achizitie" type="number" value={productForm.pretAchizitie} onChange={(pretAchizitie) => setProductForm({ ...productForm, pretAchizitie })} />
            <Field label="Pret vanzare" type="number" value={productForm.pretVanzare} onChange={(pretVanzare) => setProductForm({ ...productForm, pretVanzare })} />
            <Field label="Descriere" value={productForm.descriere} onChange={(descriere) => setProductForm({ ...productForm, descriere })} />
            <Field label="URL imagine initiala" value={productForm.imageUrl} onChange={(imageUrl) => setProductForm({ ...productForm, imageUrl })} />
            <Field label="Descriere imagine" value={productForm.imageAlt} onChange={(imageAlt) => setProductForm({ ...productForm, imageAlt })} />
            {!editing ? (
              <>
                <label className="field">
                  <span>Magazin</span>
                  <select value={productForm.idMagazin} onChange={(event) => setProductForm({ ...productForm, idMagazin: event.target.value })} required>
                    <option value="">Selecteaza magazinul</option>
                    {stores.map((store) => (
                      <option key={store.idMagazin} value={store.idMagazin}>{store.nume} - {store.oras}</option>
                    ))}
                  </select>
                </label>
                <Field label="Cantitate initiala" type="number" value={productForm.cantitateInitiala} onChange={(cantitateInitiala) => setProductForm({ ...productForm, cantitateInitiala })} />
              </>
            ) : null}
            {editing ? (
              <>
                <div className="formSection">
                  <span>Magazine in care exista produsul</span>
                  {productStoreEntries.length ? (
                    <div className="miniList">
                      {productStoreEntries.map((entry) => (
                        <div className="miniListRow" key={entry.magazin.idMagazin}>
                          <strong>{entry.magazin.nume} - {entry.magazin.oras}</strong>
                          <span>{entry.cantitate} buc. - {entry.disponibil ? "disponibil" : "indisponibil"}</span>
                        </div>
                      ))}
                    </div>
                  ) : (
                    <div className="emptyMessage">Produsul nu este asociat niciunui magazin.</div>
                  )}
                </div>
                <label className="field">
                  <span>Adauga/actualizeaza in magazin</span>
                  <select value={productForm.idMagazin} onChange={(event) => setProductForm({ ...productForm, idMagazin: event.target.value })}>
                    <option value="">Nu modifica stocul</option>
                    {stores.map((store) => (
                      <option key={store.idMagazin} value={store.idMagazin}>{store.nume} - {store.oras}</option>
                    ))}
                  </select>
                </label>
                <Field label="Cantitate in magazin" type="number" value={productForm.cantitateInitiala} onChange={(cantitateInitiala) => setProductForm({ ...productForm, cantitateInitiala })} />
              </>
            ) : null}
            <button className="primary">{editing ? "Salvare" : "Adaugare"}</button>
            {editing ? (
              <button className="secondary" type="button" onClick={cancelProductEdit}>Anulare</button>
            ) : null}
          </form>
        </div>
      ) : null}
    </div>
  );
}

function InventoryPanel({ token, canManage, canEditStock, lockedToEmployeeStore = false, userStoreId, onNotice }) {
  const [stores, setStores] = useState([]);
  const [selectedStore, setSelectedStore] = useState(userStoreId || "");
  const [storeProducts, setStoreProducts] = useState([]);
  const [otherStoresResults, setOtherStoresResults] = useState([]);
  const [catalogProducts, setCatalogProducts] = useState([]);
  const [storeForm, setStoreForm] = useState({ nume: "", adresa: "", oras: "" });
  const [editingStoreId, setEditingStoreId] = useState(null);
  const [storeFormError, setStoreFormError] = useState("");
  const [stockForm, setStockForm] = useState({ idMagazin: userStoreId || "", idProdus: "", cantitate: "" });
  const [filters, setFilters] = useState({ denumire: "", producator: "", disponibil: "", pretMinim: "", pretMaxim: "" });

  const loadStores = async () => {
    const data = await request("/api/inventory/public/magazine");
    setStores(data);
    if (lockedToEmployeeStore && userStoreId) {
      setSelectedStore(userStoreId);
      return;
    }
    if (!selectedStore && data[0]) setSelectedStore(data[0].idMagazin);
  };

  const loadCatalogProducts = async () => {
    const data = await request("/api/catalog/produse?sortare=DENUMIRE_ASC");
    setCatalogProducts(data);
  };

  const loadStoreProducts = async () => {
    if (!selectedStore) return;
    const query = new URLSearchParams();
    Object.entries(filters).forEach(([key, value]) => {
      if (value !== "") query.set(key, value);
    });
    const data = await request(`/api/inventory/public/magazine/${selectedStore}/produse?${query.toString()}`);
    setStoreProducts(data);
    if (lockedToEmployeeStore && filters.denumire && data.length === 0) {
      await loadOtherStoresForProductName(filters.denumire);
    } else {
      setOtherStoresResults([]);
    }
  };

  const loadOtherStoresForProductName = async (denumire) => {
    const foundProducts = await request(`/api/catalog/produse/cautare/denumire?denumire=${encodeURIComponent(denumire)}`);
    const checks = await Promise.all(foundProducts.map(async (product) => {
      const storesForProduct = await request(`/api/inventory/public/produse/${product.idProdus}/magazine`);
      return { product, stores: storesForProduct };
    }));
    setOtherStoresResults(checks.filter((result) => result.stores.length > 0));
  };

  useEffect(() => {
    loadStores().catch((err) => onNotice(err.message));
    if (canEditStock && !lockedToEmployeeStore) loadCatalogProducts().catch((err) => onNotice(err.message));
  }, [canEditStock]);
  useEffect(() => {
    if (lockedToEmployeeStore && userStoreId) {
      setSelectedStore(userStoreId);
      setStockForm((current) => ({ ...current, idMagazin: userStoreId }));
    }
  }, [lockedToEmployeeStore, userStoreId]);
  useEffect(() => { loadStoreProducts().catch((err) => onNotice(err.message)); }, [selectedStore]);

  const saveStore = async (event) => {
    event.preventDefault();
    setStoreFormError("");
    const validationError = validateStoreForm(storeForm);
    if (validationError) {
      setStoreFormError(validationError);
      return;
    }
    try {
      if (editingStoreId) {
        await request(`/api/manager/inventory/magazine/${editingStoreId}`, { method: "PUT", token, body: storeForm });
        onNotice("Magazin actualizat.");
      } else {
        await request("/api/manager/inventory/magazine", { method: "POST", token, body: storeForm });
        onNotice("Magazin adaugat.");
      }
    } catch (err) {
      setStoreFormError(err.message);
      return;
    }
    setEditingStoreId(null);
    setStoreForm({ nume: "", adresa: "", oras: "" });
    await loadStores();
  };

  const editStore = (store) => {
    setEditingStoreId(store.idMagazin);
    setStoreFormError("");
    setStoreForm({
      nume: store.nume || "",
      adresa: store.adresa || "",
      oras: store.oras || "",
    });
  };

  const cancelStoreEdit = () => {
    setEditingStoreId(null);
    setStoreFormError("");
    setStoreForm({ nume: "", adresa: "", oras: "" });
  };

  const deleteStore = async (idMagazin) => {
    await request(`/api/manager/inventory/magazine/${idMagazin}`, { method: "DELETE", token });
    if (String(selectedStore) === String(idMagazin)) {
      setSelectedStore("");
      setStoreProducts([]);
    }
    if (String(stockForm.idMagazin) === String(idMagazin)) {
      setStockForm((current) => ({ ...current, idMagazin: "" }));
    }
    if (String(editingStoreId) === String(idMagazin)) {
      cancelStoreEdit();
    }
    onNotice("Magazin sters.");
    await loadStores();
  };

  const updateStock = async (event) => {
    event.preventDefault();
    await request(`/api/inventory/magazine/${stockForm.idMagazin}/stocuri`, {
      method: "PUT",
      token,
      body: { idProdus: Number(stockForm.idProdus), cantitate: Number(stockForm.cantitate) },
    });
    onNotice("Stoc actualizat.");
    await loadStoreProducts();
  };

  return (
    <div className="grid two">
      <div className="panel">
        <div className="toolbar catalogToolbar">
          <label className="field">
            <span>Magazin</span>
            <select value={selectedStore} onChange={(event) => setSelectedStore(event.target.value)}>
              <option value="">Selecteaza</option>
              {stores.map((store) => <option key={store.idMagazin} value={store.idMagazin}>{store.nume} - {store.oras}</option>)}
            </select>
          </label>
          <Field label="Denumire" value={filters.denumire} onChange={(denumire) => setFilters({ ...filters, denumire })} />
          <Field label="Producator" value={filters.producator} onChange={(producator) => setFilters({ ...filters, producator })} />
          <label className="field">
            <span>Disponibil</span>
            <select value={filters.disponibil} onChange={(event) => setFilters({ ...filters, disponibil: event.target.value })}>
              <option value="">Toate</option>
              <option value="true">Disponibile</option>
              <option value="false">Indisponibile</option>
            </select>
          </label>
          <button className="primary compact" onClick={loadStoreProducts}>Filtrare</button>
        </div>
        <div className="tableWrap">
          <table>
            <thead><tr><th>Imagine</th><th>Produs</th><th>Magazin</th><th>Cantitate</th><th>Status</th></tr></thead>
            <tbody>
              {storeProducts.map((row) => (
                <tr key={`${row.magazin.idMagazin}-${row.produs.idProdus}`}>
                  <td><InventoryProductImage product={row.produs} /></td>
                  <td><strong>{row.produs.denumire}</strong><small>{row.produs.producator} · {money(row.produs.pretVanzare)}</small></td>
                  <td>{row.magazin.nume}</td>
                  <td>{row.cantitate}</td>
                  <td><span className={row.disponibil ? "pill ok" : "pill"}>{row.disponibil ? "Disponibil" : "Indisponibil"}</span></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        {lockedToEmployeeStore && otherStoresResults.length > 0 ? (
          <div className="relatedResults">
            <h3>Disponibil in alte magazine</h3>
            <div className="list">
              {otherStoresResults.map((result) => (
                <div className="listRow" key={result.product.idProdus}>
                  <span>{result.product.denumire}</span>
                  <strong>{result.stores.map((entry) => entry.magazin.nume).join(", ")}</strong>
                </div>
              ))}
            </div>
          </div>
        ) : null}
      </div>
      {canEditStock || canManage ? (
        <div className="panel stack">
          {canEditStock ? (
            <>
              <h3>Actualizare stoc</h3>
              <form className="formGrid" onSubmit={updateStock}>
                {lockedToEmployeeStore ? (
                  <div className="readonlyField">
                    <span>Magazin</span>
                    <strong>{storeName(stockForm.idMagazin, stores)}</strong>
                  </div>
                ) : (
                  <label className="field">
                    <span>Magazin</span>
                    <select value={stockForm.idMagazin} onChange={(event) => setStockForm({ ...stockForm, idMagazin: event.target.value })}>
                      <option value="">Selecteaza magazinul</option>
                      {stores.map((store) => (
                        <option key={store.idMagazin} value={store.idMagazin}>{store.nume} - {store.oras}</option>
                      ))}
                    </select>
                  </label>
                )}
                <label className="field">
                  <span>Produs</span>
                  <select value={stockForm.idProdus} onChange={(event) => setStockForm({ ...stockForm, idProdus: event.target.value })}>
                    <option value="">Selecteaza produsul</option>
                    {stockDropdownProducts(lockedToEmployeeStore, storeProducts, catalogProducts).map((product) => (
                      <option key={product.idProdus} value={product.idProdus}>{product.label}</option>
                    ))}
                  </select>
                </label>
                <Field label="Cantitate" type="number" value={stockForm.cantitate} onChange={(cantitate) => setStockForm({ ...stockForm, cantitate })} />
                <button className="primary">Actualizeaza</button>
              </form>
            </>
          ) : null}
          {canManage ? (
            <>
              <h3>Magazine</h3>
              <div className="tableWrap compactTable">
                <table>
                  <thead><tr><th>Magazin</th><th>Adresa</th><th>Oras</th><th>Actiuni</th></tr></thead>
                  <tbody>
                    {stores.map((store) => (
                      <tr key={store.idMagazin}>
                        <td><strong>{store.nume}</strong><small>#{store.idMagazin}</small></td>
                        <td>{store.adresa}</td>
                        <td>{store.oras}</td>
                        <td className="actions">
                          <button className="secondary compact" type="button" onClick={() => editStore(store)}>Editare</button>
                          <button className="danger compact" type="button" onClick={() => deleteStore(store.idMagazin)}>Stergere</button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
              <h3>{editingStoreId ? "Actualizare magazin" : "Adaugare magazin"}</h3>
              <form className="formGrid" onSubmit={saveStore}>
                {storeFormError ? <div className="error formMessage">{storeFormError}</div> : null}
                <Field label="Nume" value={storeForm.nume} onChange={(nume) => setStoreForm({ ...storeForm, nume })} />
                <Field label="Adresa" value={storeForm.adresa} onChange={(adresa) => setStoreForm({ ...storeForm, adresa })} />
                <Field label="Oras" value={storeForm.oras} onChange={(oras) => setStoreForm({ ...storeForm, oras })} />
                <button className="primary">{editingStoreId ? "Salveaza magazin" : "Adauga magazin"}</button>
                {editingStoreId ? (
                  <button className="secondary" type="button" onClick={cancelStoreEdit}>Anulare</button>
                ) : null}
              </form>
            </>
          ) : null}
        </div>
      ) : null}
    </div>
  );
}

function SalesPanel({ token, userStoreId, lockedToEmployeeStore = false, onNotice }) {
  const [stores, setStores] = useState([]);
  const [availableProducts, setAvailableProducts] = useState([]);
  const [checkout, setCheckout] = useState({ idMagazin: userStoreId || "", metodaPlata: "CARD", idProdus: "", cantitate: 1 });
  const [cart, setCart] = useState([]);
  const [sales, setSales] = useState([]);
  const [historyStore, setHistoryStore] = useState(userStoreId || "");

  const selectedProduct = availableProducts.find((row) => String(row.produs.idProdus) === String(checkout.idProdus));

  const loadStores = async () => {
    const data = await request("/api/inventory/public/magazine");
    setStores(data);
    if (lockedToEmployeeStore && userStoreId) {
      setCheckout((current) => ({ ...current, idMagazin: userStoreId }));
      setHistoryStore(userStoreId);
      return;
    }
    if (!checkout.idMagazin && data[0]) {
      setCheckout((current) => ({ ...current, idMagazin: data[0].idMagazin }));
      setHistoryStore(data[0].idMagazin);
    }
  };

  const loadAvailableProducts = async (idMagazin) => {
    if (!idMagazin) {
      setAvailableProducts([]);
      return;
    }
    const data = await request(`/api/inventory/public/magazine/${idMagazin}/produse?disponibil=true&sortare=DENUMIRE_ASC`);
    setAvailableProducts(data);
  };

  useEffect(() => { loadStores().catch((err) => onNotice(err.message)); }, []);
  useEffect(() => { loadAvailableProducts(checkout.idMagazin).catch((err) => onNotice(err.message)); }, [checkout.idMagazin]);

  const addToCart = () => {
    if (!checkout.idProdus || Number(checkout.cantitate) <= 0) return;
    setCart([...cart, { idProdus: Number(checkout.idProdus), cantitate: Number(checkout.cantitate) }]);
    setCheckout({ ...checkout, idProdus: "", cantitate: 1 });
  };

  const submitSale = async () => {
    const sale = await request("/api/sales/checkout", {
      method: "POST",
      token,
      body: { idMagazin: Number(checkout.idMagazin), metodaPlata: checkout.metodaPlata, iteme: cart },
    });
    setCart([]);
    onNotice(`Vanzare #${sale.idVanzare} inregistrata.`);
  };

  const loadSales = async () => {
    if (historyStore) {
      setSales(await request(`/api/sales/magazine/${historyStore}`, { token }));
    }
  };

  return (
    <div className="grid two">
      <div className="panel stack">
        <h3>Checkout</h3>
        <div className="formGrid">
          {lockedToEmployeeStore ? (
            <div className="readonlyField">
              <span>Magazin</span>
              <strong>{storeName(checkout.idMagazin, stores)}</strong>
            </div>
          ) : (
            <label className="field">
              <span>Magazin</span>
              <select value={checkout.idMagazin} onChange={(event) => {
                setCheckout({ ...checkout, idMagazin: event.target.value, idProdus: "" });
                setHistoryStore(event.target.value);
                setCart([]);
              }}>
                <option value="">Selecteaza magazinul</option>
                {stores.map((store) => (
                  <option key={store.idMagazin} value={store.idMagazin}>{store.nume} - {store.oras}</option>
                ))}
              </select>
            </label>
          )}
          <label className="field">
            <span>Metoda plata</span>
            <select value={checkout.metodaPlata} onChange={(event) => setCheckout({ ...checkout, metodaPlata: event.target.value })}>
              <option value="CARD">Card</option>
              <option value="CASH">Cash</option>
            </select>
          </label>
          <label className="field">
            <span>Produs</span>
            <select value={checkout.idProdus} onChange={(event) => setCheckout({ ...checkout, idProdus: event.target.value })}>
              <option value="">Selecteaza produsul</option>
              {availableProducts.map((row) => (
                <option key={row.produs.idProdus} value={row.produs.idProdus}>
                  {row.produs.denumire} - stoc {row.cantitate} - {money(row.produs.pretVanzare)}
                </option>
              ))}
            </select>
          </label>
          <Field label="Cantitate" type="number" value={checkout.cantitate} onChange={(cantitate) => setCheckout({ ...checkout, cantitate })} />
          <button className="secondary" type="button" onClick={addToCart}>Adauga in cos</button>
          <button className="primary" type="button" onClick={submitSale} disabled={!cart.length}>Finalizeaza</button>
        </div>
        {selectedProduct ? (
          <div className="stockHint">
            Stoc disponibil: <strong>{selectedProduct.cantitate}</strong> bucati
          </div>
        ) : null}
        <div className="list">
          {cart.map((item, index) => (
            <div className="listRow" key={`${item.idProdus}-${index}`}>
              <span>{productNameForCart(item.idProdus, availableProducts)}</span>
              <strong>{item.cantitate} buc.</strong>
            </div>
          ))}
        </div>
      </div>
      <div className="panel">
        <div className="toolbar">
          {lockedToEmployeeStore ? (
            <div className="readonlyField compactReadonly">
              <span>Magazin istoric</span>
              <strong>{storeName(historyStore, stores)}</strong>
            </div>
          ) : (
            <label className="field">
              <span>Magazin istoric</span>
              <select value={historyStore} onChange={(event) => setHistoryStore(event.target.value)}>
                <option value="">Selecteaza magazinul</option>
                {stores.map((store) => (
                  <option key={store.idMagazin} value={store.idMagazin}>{store.nume} - {store.oras}</option>
                ))}
              </select>
            </label>
          )}
          <button className="primary compact" onClick={loadSales}>Incarca vanzari</button>
        </div>
        <div className="tableWrap">
          <table>
            <thead><tr><th>Vanzare</th><th>Data</th><th>Total</th><th>Iteme</th></tr></thead>
            <tbody>
              {sales.map((sale) => (
                <tr key={sale.idVanzare}>
                  <td>#{sale.idVanzare}<small>{sale.metodaPlata}</small></td>
                  <td>{formatDate(sale.dataVanzare)}</td>
                  <td>{money(sale.totalGeneral)}</td>
                  <td>{sale.iteme.map((item) => `${item.denumireSnapshot} x${item.cantitate}`).join(", ")}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}

function UsersPanel({ token, currentUsername, onNotice }) {
  const [users, setUsers] = useState([]);
  const [roleFilter, setRoleFilter] = useState("");
  const [editingUserId, setEditingUserId] = useState(null);
  const [userForm, setUserForm] = useState(blankUser());

  const loadUsers = async () => {
    setUsers(await request("/api/users/all", { token }));
  };

  const filteredUsers = users.filter((user) => !roleFilter || normalizeRole(user.role) === roleFilter);

  const saveUser = async (event) => {
    event.preventDefault();
    const role = userForm.role;
    if (editingUserId) {
      const path = role === "ANGAJAT" ? `/api/users/employees/${editingUserId}` : `/api/users/simple/${editingUserId}`;
      const body = role === "ANGAJAT"
        ? { username: userForm.username, idMagazinLucru: Number(userForm.idMagazinLucru) }
        : { username: userForm.username, role };
      await request(path, { method: "PUT", token, body });
      onNotice("Utilizator actualizat.");
    } else {
      const path = role === "ANGAJAT" ? "/api/users/register-employee" : "/api/users/register";
      const body = role === "ANGAJAT"
        ? { username: userForm.username, parola: userForm.parola, idMagazinLucru: Number(userForm.idMagazinLucru) }
        : { username: userForm.username, parola: userForm.parola, role };
      await request(path, { method: "POST", token, body });
      onNotice("Utilizator creat.");
    }
    setEditingUserId(null);
    setUserForm(blankUser());
    await loadUsers();
  };

  const editUser = (user) => {
    const role = normalizeRole(user.role);
    setEditingUserId(user.id);
    setUserForm({
      username: user.username || "",
      parola: "",
      role,
      idMagazinLucru: user.idMagazinLucru || "",
    });
  };

  const deleteUser = async (id) => {
    const user = users.find((candidate) => candidate.id === id);
    if (user?.username === currentUsername) {
      onNotice("Nu poti sterge contul de administrator cu care esti autentificata.");
      return;
    }
    await request(`/api/users/${id}`, { method: "DELETE", token });
    onNotice("Utilizator sters.");
    await loadUsers();
  };

  useEffect(() => { loadUsers().catch((err) => onNotice(err.message)); }, []);

  return (
    <div className="grid two">
      <div className="panel">
        <div className="toolbar usersToolbar">
          <label className="field">
            <span>Filtru rol</span>
            <select value={roleFilter} onChange={(event) => setRoleFilter(event.target.value)}>
              <option value="">Toti utilizatorii</option>
              <option value="CLIENT">Clienti</option>
              <option value="ANGAJAT">Angajati</option>
              <option value="MANAGER">Manageri</option>
              <option value="ADMIN">Administratori</option>
            </select>
          </label>
          <button className="secondary compact" onClick={loadUsers}>Reincarca</button>
        </div>
        <div className="tableWrap">
          <table>
            <thead><tr><th>Id</th><th>Username</th><th>Rol</th><th>Magazin</th><th>Actiuni</th></tr></thead>
            <tbody>
              {filteredUsers.map((user) => (
                <tr key={user.id}>
                  <td>{user.id}</td>
                  <td>{user.username}</td>
                  <td>{roleLabels[normalizeRole(user.role)] || user.role}</td>
                  <td>{user.idMagazinLucru || "-"}</td>
                  <td className="actions">
                    <button className="secondary compact" onClick={() => editUser(user)}>Editare</button>
                    <button
                      className="danger compact"
                      disabled={user.username === currentUsername}
                      title={user.username === currentUsername ? "Nu poti sterge contul cu care esti autentificata." : "Sterge utilizator"}
                      onClick={() => deleteUser(user.id)}
                    >
                      Stergere
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
      <div className="panel stack">
        <h3>{editingUserId ? "Actualizare utilizator" : "Adaugare utilizator"}</h3>
        <form className="formGrid" onSubmit={saveUser}>
          <Field label="Username" value={userForm.username} onChange={(username) => setUserForm({ ...userForm, username })} />
          {!editingUserId ? (
            <Field label="Parola" type="password" value={userForm.parola} onChange={(parola) => setUserForm({ ...userForm, parola })} />
          ) : null}
          <label className="field">
            <span>Rol</span>
            <select value={userForm.role} onChange={(event) => setUserForm({ ...userForm, role: event.target.value })}>
              <option value="CLIENT">Client</option>
              <option value="ANGAJAT">Angajat</option>
              <option value="MANAGER">Manager</option>
              <option value="ADMIN">Administrator</option>
            </select>
          </label>
          {userForm.role === "ANGAJAT" ? (
            <Field label="Id magazin lucru" type="number" value={userForm.idMagazinLucru} onChange={(idMagazinLucru) => setUserForm({ ...userForm, idMagazinLucru })} />
          ) : null}
          <button className="primary">{editingUserId ? "Salvare" : "Adaugare"}</button>
          {editingUserId ? (
            <button className="secondary" type="button" onClick={() => { setEditingUserId(null); setUserForm(blankUser()); }}>Anulare</button>
          ) : null}
        </form>
      </div>
    </div>
  );
}

function ProductImage({ product }) {
  const image = product.imagini?.[0];
  if (!image?.urlImagine) {
    return <div className="imageFallback">Fara imagine</div>;
  }
  return (
    <img
      className="productThumb"
      src={image.urlImagine}
      alt={image.descriereAlternativa || product.denumire}
      onError={(event) => applyImageFallback(event)}
    />
  );
}

function InventoryProductImage({ product }) {
  const imageUrl = product.imagini?.[0];
  if (!imageUrl) {
    return <div className="imageFallback">Fara imagine</div>;
  }
  return <img className="productThumb" src={imageUrl} alt={product.denumire} onError={(event) => applyImageFallback(event)} />;
}

function productNameForCart(idProdus, availableProducts) {
  const product = availableProducts.find((row) => row.produs.idProdus === idProdus);
  return product ? product.produs.denumire : `Produs #${idProdus}`;
}

function storeName(idMagazin, stores) {
  const store = stores.find((item) => String(item.idMagazin) === String(idMagazin));
  if (!store) return idMagazin ? `Magazin #${idMagazin}` : "Magazin necunoscut";
  return `${store.nume} - ${store.oras}`;
}

function stockDropdownProducts(lockedToEmployeeStore, storeProducts, catalogProducts) {
  if (lockedToEmployeeStore) {
    return storeProducts.map((row) => ({
      idProdus: row.produs.idProdus,
      label: `${row.produs.denumire} - ${row.produs.producator} - stoc ${row.cantitate}`,
    }));
  }
  return catalogProducts.map((product) => ({
    idProdus: product.idProdus,
    label: `${product.denumire} - ${product.producator}`,
  }));
}

function blankProduct() {
  return {
    denumire: "",
    producator: "",
    pretAchizitie: "",
    pretVanzare: "",
    descriere: "",
    imageUrl: "",
    imageAlt: "",
    idMagazin: "",
    cantitateInitiala: 0,
  };
}

function blankUser() {
  return { username: "", parola: "", role: "CLIENT", idMagazinLucru: "" };
}

function normalizeProduct(form) {
  const imagini = form.imageUrl ? [{ urlImagine: form.imageUrl, descriereAlternativa: form.imageAlt }] : [];
  return {
    denumire: form.denumire,
    producator: form.producator,
    pretAchizitie: Number(form.pretAchizitie),
    pretVanzare: Number(form.pretVanzare),
    descriere: form.descriere,
    imagini,
  };
}

function validateProductForm(form, isEditing) {
  if (!form.denumire.trim()) return "Completeaza denumirea produsului.";
  if (!form.producator.trim()) return "Completeaza producatorul.";
  if (!isPositiveNumber(form.pretAchizitie)) return "Pretul de achizitie trebuie sa fie un numar mai mare decat 0.";
  if (!isPositiveNumber(form.pretVanzare)) return "Pretul de vanzare trebuie sa fie un numar mai mare decat 0.";
  if (Number(form.pretVanzare) < Number(form.pretAchizitie)) return "Pretul de vanzare nu poate fi mai mic decat pretul de achizitie.";
  if (form.imageUrl.trim() && !isHttpUrl(form.imageUrl)) return "URL-ul imaginii trebuie sa inceapa cu http:// sau https://.";
  if (isEditing && form.idMagazin && !Number.isInteger(Number(form.cantitateInitiala))) return "Cantitatea pentru magazin trebuie sa fie un numar intreg.";
  if (isEditing && form.idMagazin && Number(form.cantitateInitiala) < 0) return "Cantitatea pentru magazin nu poate fi negativa.";
  if (!isEditing && !Number.isInteger(Number(form.cantitateInitiala))) return "Cantitatea initiala trebuie sa fie un numar intreg.";
  if (!isEditing && Number(form.cantitateInitiala) < 0) return "Cantitatea initiala nu poate fi negativa.";
  return "";
}

function validateStoreForm(form) {
  if (!form.nume.trim()) return "Completeaza numele magazinului.";
  if (!form.adresa.trim()) return "Completeaza adresa magazinului.";
  if (!form.oras.trim()) return "Completeaza orasul magazinului.";
  return "";
}

function isPositiveNumber(value) {
  const number = Number(value);
  return Number.isFinite(number) && number > 0;
}

function isHttpUrl(value) {
  try {
    const url = new URL(value);
    return url.protocol === "http:" || url.protocol === "https:";
  } catch {
    return false;
  }
}

function applyImageFallback(event) {
  if (event.currentTarget.src !== FALLBACK_IMAGE_URL) {
    event.currentTarget.src = FALLBACK_IMAGE_URL;
  }
}

function money(value) {
  return new Intl.NumberFormat("ro-RO", { style: "currency", currency: "RON" }).format(Number(value || 0));
}

function formatDate(value) {
  return value ? new Date(value).toLocaleString("ro-RO") : "";
}

createRoot(document.getElementById("root")).render(<App />);
