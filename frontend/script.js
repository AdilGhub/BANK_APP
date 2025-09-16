const API = "http://localhost:8080";
let pin = null;

async function login() {
  pin = document.getElementById("pinInput").value;
  let res = await fetch(`${API}/balance?pin=${pin}`);
  let bal = await res.text();
  if (bal != -1) {
    document.getElementById("login").style.display = "none";
    document.getElementById("menu").style.display = "block";
  } else {
    document.getElementById("loginMsg").innerText = "❌ Wrong PIN";
  }
}

async function checkBalance() {
  let res = await fetch(`${API}/balance?pin=${pin}`);
  let bal = await res.text();
  document.getElementById("operation").innerHTML = `💰 Balance: ₹${bal}`;
}

function showDeposit() {
  document.getElementById("operation").innerHTML = `
    <input type="number" id="dep" placeholder="Amount">
    <button onclick="deposit()">Deposit</button>`;
}

async function deposit() {
  let amt = document.getElementById("dep").value;
  let res = await fetch(`${API}/deposit?pin=${pin}&amount=${amt}`, {method:"POST"});
  let bal = await res.text();
  document.getElementById("message").innerText = (bal != -1)? `✅ Balance: ₹${bal}` : "❌ Failed";
}

function showWithdraw() {
  document.getElementById("operation").innerHTML = `
    <input type="number" id="wd" placeholder="Amount">
    <button onclick="withdraw()">Withdraw</button>`;
}

async function withdraw() {
  let amt = document.getElementById("wd").value;
  let res = await fetch(`${API}/withdraw?pin=${pin}&amount=${amt}`, {method:"POST"});
  let bal = await res.text();
  document.getElementById("message").innerText = (bal != -1)? `✅ Balance: ₹${bal}` : "❌ Failed";
}

function showChangePin() {
  document.getElementById("operation").innerHTML = `
    <input type="password" id="newPin" maxlength="4" placeholder="New PIN">
    <button onclick="changePin()">Change</button>`;
}

async function changePin() {
  let newPin = document.getElementById("newPin").value;
  let res = await fetch(`${API}/changepin?oldPin=${pin}&newPin=${newPin}`, {method:"POST"});
  let msg = await res.text();
  document.getElementById("message").innerText = msg;
  if (msg.includes("successfully")) pin = newPin;
}

function logout() {
  pin = null;
  document.getElementById("menu").style.display = "none";
  document.getElementById("login").style.display = "block";
  document.getElementById("pinInput").value = "";
}
