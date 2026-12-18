const money = value => new Intl.NumberFormat("en-IN",{style:"currency",currency:"INR"}).format(Number(value||0));
const el = id => document.getElementById(id);
let knownAccounts = [];

async function api(path, method = "GET", payload) {
  const options = { method, headers: {"Content-Type":"application/json"} };
  if (payload !== undefined) options.body = JSON.stringify(payload);
  const res = await fetch(path, options);
  if (!res.ok) {
    const body = await res.json().catch(() => ({}));
    throw new Error(body.error || "Request failed (" + res.status + ")");
  }
  return res.status === 204 ? null : res.json();
}

function notice(message, error = false) {
  const node = el("notice");
  node.textContent = message;
  node.classList.toggle("error", error);
}

function tableRow(values) {
  const tr = document.createElement("tr");
  values.forEach(v => {
    const td = document.createElement("td");
    td.textContent = String(v);
    tr.appendChild(td);
  });
  return tr;
}

function updateOptions(id, data) {
  const select = el(id);
  const prior = select.value;
  select.replaceChildren();
  data.forEach(account => {
    const opt = document.createElement("option");
    opt.value = String(account.id);
    opt.textContent = "#" + account.id + " · " + account.owner;
    select.appendChild(opt);
  });
  if (data.some(a => String(a.id) === prior)) select.value = prior;
}

async function refresh() {
  const [accounts, summary, entries] = await Promise.all([
    api("/api/accounts"), api("/api/summary"), api("/api/transactions")
  ]);
  knownAccounts = accounts;
  el("totalBalance").textContent = money(summary.totalBalance);
  el("accountCount").textContent = summary.accounts;
  el("ledgerCount").textContent = summary.ledgerEntries;
  ["moneyAccount","fromAccount","toAccount"].forEach(id => updateOptions(id, accounts));
  const accountTable = el("accountsTable");
  accountTable.replaceChildren();
  accounts.forEach(a => accountTable.appendChild(tableRow(["#" + a.id,a.owner,money(a.balance)])));
  if (!accounts.length) accountTable.appendChild(tableRow(["—","No accounts yet","—"]));
  const activityTable = el("activityTable");
  activityTable.replaceChildren();
  entries.forEach(e => activityTable.appendChild(tableRow([
    e.type.replace("_"," "), "#" + e.accountId, money(e.amount),
    new Date(e.createdAt).toLocaleString()
  ])));
  if (!entries.length) activityTable.appendChild(tableRow(["No activity","—","—","—"]));
}

async function handleSubmit(event, fn) {
  event.preventDefault();
  try {
    await fn();
    notice("Operation completed successfully.");
    event.currentTarget.reset();
    await refresh();
  } catch (error) {
    notice(error.message, true);
  }
}

el("createForm").addEventListener("submit", event => handleSubmit(event, async () => {
  await api("/api/accounts","POST",{owner:el("owner").value});
}));

el("moneyForm").addEventListener("submit", event => handleSubmit(event, async () => {
  const id = el("moneyAccount").value;
  if (!id) throw new Error("Create an account first.");
  await api("/api/accounts/" + id + "/" + el("moneyType").value,
    "POST", {amount:Number(el("moneyAmount").value)});
}));

el("transferForm").addEventListener("submit", event => handleSubmit(event, async () => {
  const from = el("fromAccount").value;
  const to = el("toAccount").value;
  if (!from || !to) throw new Error("Create two accounts first.");
  await api("/api/transfers","POST",{
    fromAccountId:Number(from), toAccountId:Number(to),
    amount:Number(el("transferAmount").value)
  });
}));

refresh().catch(error => notice("Unable to load dashboard: " + error.message,true));
