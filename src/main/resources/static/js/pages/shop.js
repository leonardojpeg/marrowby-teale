// The shop (design §11.3): offers from the server, purchases through POST /api/me/purchases.
import { api, ApiError, showError } from '../lib/api.js';
import { requireRole } from '../lib/auth.js';
import { el } from '../lib/inline.js';
import { number } from '../lib/format.js';

const errorEl = document.getElementById('page-error');
const successEl = document.getElementById('page-success');

function renderWallet(wallet) {
  document.getElementById('w-sp').textContent = number(wallet.storyPoints);
  document.getElementById('w-beans').textContent = number(wallet.coffeeBeans);
  document.getElementById('w-lucky').textContent = number(wallet.luckyCommits);
  document.getElementById('w-ducks').textContent = number(wallet.rubberDucks);
}

async function buy(offer, quantityInput, button) {
  errorEl.hidden = true;
  successEl.hidden = true;
  button.disabled = true;
  const quantity = quantityInput ? Number(quantityInput.value) : 1;
  try {
    const purchase = await api('/api/me/purchases', { method: 'POST', body: { offerId: offer.id, quantity } });
    renderWallet(purchase.wallet);
    successEl.textContent = `Bought ${quantity} × ${offer.name} for ${number(purchase.totalPrice)} Story Points.`;
    successEl.hidden = false;
  } catch (error) {
    if (error instanceof ApiError && error.code === 'INSUFFICIENT_STORY_POINTS') {
      showError(errorEl, new Error(`${error.message} Pass lessons to earn more.`));
    } else {
      showError(errorEl, error);
    }
  } finally {
    button.disabled = false;
  }
}

function renderOffers(offers) {
  const box = document.getElementById('offers');
  box.textContent = '';
  offers.forEach((offer) => {
    const card = el('div', 'card offer');
    card.appendChild(el('h2', null, offer.name));
    const bundle = offer.quantity > 1 ? `${offer.quantity} per pack, ` : '';
    card.appendChild(el('p', 'price', `${bundle}${number(offer.price)} Story Points`));
    let quantityInput = null;
    if (offer.kind === 'MATERIAL') {
      const label = el('label', null, 'Quantity');
      quantityInput = document.createElement('input');
      quantityInput.type = 'number';
      quantityInput.min = '1';
      quantityInput.max = '99';
      quantityInput.value = '1';
      label.appendChild(quantityInput);
      card.appendChild(label);
    } else {
      card.appendChild(el('p', 'muted', 'A desk item at +0, ready for alchemy.'));
    }
    const button = el('button', 'primary', 'Buy');
    button.type = 'button';
    button.setAttribute('aria-label', `Buy ${offer.name}`);
    button.addEventListener('click', () => buy(offer, quantityInput, button));
    card.appendChild(button);
    box.appendChild(card);
  });
}

async function load() {
  if (!requireRole('PLAYER')) return;
  try {
    const [offers, inventory] = await Promise.all([api('/api/shop/offers'), api('/api/me/inventory')]);
    renderOffers(offers);
    renderWallet(inventory.wallet);
  } catch (error) {
    showError(errorEl, error);
  }
}

load();
