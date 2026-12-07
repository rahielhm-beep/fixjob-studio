let state = loadState();
let currentScreen = 'explore';
let previousScreen = 'explore';
let currentDivision = 'Kampala';
let selectedCategory = 'All';
let searchQuery = '';
let sortOrder = 'rating';
let selectedProId = 'pro_1';
let selectedServiceId = 'svc_1';
let postJobCategory = 'Plumbing';
let postJobTiming = 'TODAY';
let postJobPhotoData = null;
let checkoutContext = null; // { type: 'DIRECT' | 'QUOTE', proId, title, amountUgx, quoteId, jobId }
let checkoutProvider = 'MTN';
let activeOrdersTab = 'active';
let activeProLeadsTab = 'new';
let activeProJobsTab = 'active';
let activeBookingId = null;
let pendingAuthAction = null;
let signupRole = 'CUSTOMER';
let quoteTargetJobId = null;
let unlockTargetJobId = null;
let completeTargetBookingId = null;
let reviewTargetBookingId = null;
let reviewSelectedStars = 5;

// 3-Step Guided Matcher State
let matcherState = {
  step: 1,
  category: 'Plumbing',
  issue: 'Pipe / Tap Leak',
  title: '',
  description: '',
  photo: null,
  division: 'Nakawa',
  neighborhood: '',
  timing: 'TODAY',
  budgetUgx: 100000,
  requestedProIds: []
};

function loadState() {
  let parsed = null;
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) parsed = JSON.parse(raw);
  } catch (e) {}
  if (!parsed) parsed = getSeedData();

  if (parsed.pros) {
    parsed.pros.forEach(p => {
      if (!p.subscriptionStatus) p.subscriptionStatus = 'ACTIVE';
      if (!p.subscriptionFeeUgx) p.subscriptionFeeUgx = 20000;
      if (!p.subscriptionDueDate) p.subscriptionDueDate = '2026-04-15';
      if (p.graceDaysLeft === undefined) p.graceDaysLeft = 3;
      if (p.reminderSent === undefined) p.reminderSent = false;
    });
  }
  return parsed;
}

function saveState() {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
}

function resetDemoData() {
  state = getSeedData();
  saveState();
  showToast('Demo data reset cleanly.');
  switchScreen('explore');
}

function escapeHtml(str) {
  if (str === null || str === undefined) return '';
  return String(str).replace(/[&<>"']/g, m => ({ '&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;' }[m]));
}

function formatUgx(n) {
  return 'UGX ' + Math.round(Number(n) || 0).toLocaleString('en-US');
}

function normalizePhone(phone) {
  let digits = String(phone).replace(/\D/g, '');
  if (digits.startsWith('0')) digits = '256' + digits.slice(1);
  if (!digits.startsWith('256')) digits = '256' + digits;
  return '+' + digits;
}

function getCurrentUser() {
  if (!state.currentUserId) return null;
  return state.users.find(u => u.id === state.currentUserId) || null;
}

function getCurrentProProfile() {
  const user = getCurrentUser();
  if (!user) return null;
  return state.pros.find(p => p.userId === user.id || p.id === user.proId) || null;
}

function getDefaultHomeScreen() {
  const user = getCurrentUser();
  return (user && user.activeMode === 'PRO') ? 'proLeads' : 'explore';
}

function showToast(msg, type = 'success') {
  const box = document.getElementById('toastBox');
  const text = document.getElementById('toastText');
  const icon = document.getElementById('toastIcon');
  text.innerText = msg;
  box.className = 'fixed top-5 right-5 z-[100] max-w-sm w-[92%] sm:w-auto px-4 py-3 rounded-xl border shadow-xl text-xs font-semibold flex items-center gap-2.5 ' +
    (type === 'error' ? 'bg-red-50 border-red-200 text-red-800' : 'bg-white border-border text-dark');
  icon.setAttribute('data-lucide', type === 'error' ? 'alert-circle' : 'check-circle-2');
  icon.className = 'w-4 h-4 flex-shrink-0 ' + (type === 'error' ? 'text-red-600' : 'text-success');
  box.classList.remove('hidden');
  lucide.createIcons();
  clearTimeout(window.__toastTimer);
  window.__toastTimer = setTimeout(() => box.classList.add('hidden'), 3400);
}

// AUTHENTICATION
function openAuthModal(tab = 'signin', returnAction = null) {
  pendingAuthAction = returnAction;
  switchAuthTab(tab);
  document.getElementById('loginError').classList.add('hidden');
  document.getElementById('signupError').classList.add('hidden');
  document.getElementById('authModal').classList.remove('hidden');
  const card = document.getElementById('authModalCard');
  if (card) card.scrollTop = 0;
  syncVisualViewport();
  lucide.createIcons();
}

function closeAuthModal() {
  document.getElementById('authModal').classList.add('hidden');
}

function switchAuthTab(tab) {
  const isSignIn = tab === 'signin';
  document.getElementById('signInForm').classList.toggle('hidden', !isSignIn);
  document.getElementById('signUpForm').classList.toggle('hidden', isSignIn);
  document.getElementById('authTabSignIn').className = isSignIn ? 'py-2 rounded-lg bg-white text-dark shadow-xs' : 'py-2 rounded-lg text-muted';
  document.getElementById('authTabSignUp').className = !isSignIn ? 'py-2 rounded-lg bg-white text-dark shadow-xs' : 'py-2 rounded-lg text-muted';
}

function setSignupRole(role) {
  signupRole = role;
  const isPro = role === 'PRO';
  document.getElementById('signupRoleCust').className = !isPro ? 'p-2.5 rounded-xl border text-left border-brand bg-violet-50 text-brand' : 'p-2.5 rounded-xl border text-left border-border text-slate-700';
  document.getElementById('signupRolePro').className = isPro ? 'p-2.5 rounded-xl border text-left border-brand bg-violet-50 text-brand' : 'p-2.5 rounded-xl border text-left border-border text-slate-700';
  document.getElementById('signupProFields').classList.toggle('hidden', !isPro);
  document.getElementById('signupBizName').required = isPro;
  document.getElementById('signupBio').required = isPro;
}

function fillDemoLogin(type) {
  if (type === 'customer') {
    document.getElementById('loginPhone').value = '+256772123456';
  } else {
    document.getElementById('loginPhone').value = '+256782998877';
  }
  document.getElementById('loginPassword').value = 'password123';
}

function handleSignIn(e) {
  e.preventDefault();
  const phone = normalizePhone(document.getElementById('loginPhone').value);
  const pass = document.getElementById('loginPassword').value;
  const errEl = document.getElementById('loginError');

  const user = state.users.find(u => normalizePhone(u.phone) === phone && u.password === pass);
  if (!user) {
    errEl.innerText = 'Invalid phone number or password.';
    errEl.classList.remove('hidden');
    return;
  }

  state.currentUserId = user.id;
  saveState();
  closeAuthModal();
  showToast('Signed in as ' + user.name);
  runPendingAuthOrRoute(user);
}

function handleSignUp(e) {
  e.preventDefault();
  const name = document.getElementById('signupName').value.trim();
  const phone = normalizePhone(document.getElementById('signupPhone').value);
  const division = document.getElementById('signupDivision').value;
  const neighborhood = document.getElementById('signupNeighborhood').value.trim();
  const password = document.getElementById('signupPassword').value;
  const errEl = document.getElementById('signupError');

  if (state.users.some(u => normalizePhone(u.phone) === phone)) {
    errEl.innerText = 'An account with this phone number already exists.';
    errEl.classList.remove('hidden');
    return;
  }

  const userId = 'user_' + Date.now();
  const newUser = {
    id: userId,
    name,
    phone,
    password,
    role: signupRole,
    activeMode: signupRole,
    division,
    neighborhood,
    momoProvider: 'MTN',
    momoNumber: phone,
    isVerified: true
  };

  if (signupRole === 'PRO') {
    const bizName = document.getElementById('signupBizName').value.trim();
    const category = document.getElementById('signupCategory').value;
    const baseRate = Math.max(20000, Number(document.getElementById('signupRate').value) || 60000);
    const bio = document.getElementById('signupBio').value.trim();
    const proId = 'pro_' + Date.now();
    newUser.proId = proId;

    state.pros.unshift({
      id: proId,
      userId,
      businessName: bizName,
      category,
      bio,
      experienceYears: 3,
      baseLocation: neighborhood + ', ' + division,
      divisions: [division, 'Central'],
      tradeLicenseLabel: 'ID & Trade Verified',
      rating: 5.0,
      reviewCount: 1,
      baseRateUgx: baseRate,
      rateLabel: 'callout',
      isAvailable: true,
      availableBalanceUgx: 0,
      escrowBalanceUgx: 0,
      avgResponseMins: 15,
      quotesSentBaseline: 0,
      jobsWonBaseline: 0,
      unlockedJobIds: [],
      subscriptionStatus: 'ACTIVE',
      subscriptionFeeUgx: 20000,
      subscriptionDueDate: '2026-05-15',
      graceDaysLeft: 3,
      reminderSent: false,
      workPhoto: 'https://images.unsplash.com/photo-1581244277943-fe4a9c777189?w=800',
      services: [
        { id: 'svc_' + Date.now(), title: category + ' Assessment & Repair', price: baseRate, unit: 'callout', desc: bio }
      ],
      reviews: []
    });
  }

  state.users.push(newUser);
  state.currentUserId = userId;
  saveState();
  closeAuthModal();
  showToast(signupRole === 'PRO' ? 'Pro profile created and listed!' : 'Welcome to Fixjob, ' + name + '!');
  runPendingAuthOrRoute(newUser);
}

function runPendingAuthOrRoute(user) {
  if (pendingAuthAction) {
    const fn = pendingAuthAction;
    pendingAuthAction = null;
    fn();
    return;
  }
  if (user.activeMode === 'PRO') {
    switchScreen('proLeads');
  } else {
    switchScreen(currentScreen);
  }
}

function signOut() {
  state.currentUserId = null;
  saveState();
  showToast('Signed out.');
  switchScreen('explore');
}

function requireAuth(actionFn) {
  if (getCurrentUser()) {
    actionFn();
  } else {
    openAuthModal('signin', actionFn);
  }
}

// NAVIGATION & HEADER
function switchScreen(screen) {
  if (screen !== 'checkout' && screen !== 'profile') {
    previousScreen = currentScreen;
  }
  currentScreen = screen;

  const screens = ['explore', 'matcher', 'profile', 'postJob', 'orders', 'checkout', 'jobDetail', 'proLeads', 'proJobs', 'proWallet', 'account'];
  screens.forEach(s => {
    const el = document.getElementById('screen' + s.charAt(0).toUpperCase() + s.slice(1));
    if (el) {
      el.classList.toggle('hidden', s !== screen);
      if (s === 'jobDetail' || s === 'matcher') {
        if (s === screen) el.classList.add('flex');
        else el.classList.remove('flex');
      }
    }
  });

  // Mobile bottom nav hidden on focused flows
  const hideNavOn = ['profile', 'matcher', 'checkout', 'jobDetail'];
  document.getElementById('bottomNav').classList.toggle('hidden', hideNavOn.includes(screen));

  renderDesktopNav();
  renderHeaderAuth();
  renderBottomNav();

  if (screen === 'explore') renderPros();
  if (screen === 'postJob') renderPostJobCategories();
  if (screen === 'orders') renderOrdersScreen();
  if (screen === 'proLeads') renderProLeads();
  if (screen === 'proJobs') renderProJobsScreen();
  if (screen === 'proWallet') renderProWalletScreen();
  if (screen === 'account') renderAccountScreen();

  window.scrollTo(0, 0);
  lucide.createIcons();
}

function renderDesktopNav() {
  const container = document.getElementById('desktopNavLinks');
  if (!container) return;
  const user = getCurrentUser();
  const isPro = user && user.activeMode === 'PRO';

  const tabs = isPro ? [
    { id: 'proLeads', label: 'Lead Feed', icon: 'inbox' },
    { id: 'proJobs', label: 'My Jobs', icon: 'briefcase' },
    { id: 'proWallet', label: 'MoMo Wallet', icon: 'wallet' },
    { id: 'account', label: 'Account', icon: 'user' }
  ] : [
    { id: 'explore', label: 'Explore Pros', icon: 'compass' },
    { id: 'matcher', label: 'Get Matched', icon: 'sparkles', isMatcher: true },
    { id: 'postJob', label: 'Post a Job', icon: 'plus-circle' },
    { id: 'orders', label: 'My Orders', icon: 'clock' }
  ];

  container.innerHTML = tabs.map(t => {
    const active = currentScreen === t.id;
    const clickHandler = t.isMatcher ? 'openMatcher()' : `handleNavTap('${t.id}')`;
    return `
      <button onclick="${clickHandler}" class="flex items-center gap-1.5 px-3.5 py-2 rounded-xl text-xs font-semibold transition-colors ${active ? 'bg-violet-50 text-brand' : 'text-slate-600 hover:text-dark hover:bg-slate-100/70'}">
        <i data-lucide="${t.icon}" class="w-4 h-4"></i>
        <span>${t.label}</span>
      </button>
    `;
  }).join('');
}

function renderHeaderAuth() {
  const container = document.getElementById('headerAuthArea');
  const user = getCurrentUser();
  const pro = getCurrentProProfile();

  if (!user) {
    container.innerHTML = `
      <button onclick="openAuthModal('signin')" class="text-xs font-semibold text-dark hover:text-brand px-3 py-2 rounded-xl hover:bg-slate-100 transition-colors">Sign In</button>
      <button onclick="openAuthModal('signup')" class="text-xs font-bold bg-brand hover:bg-brand-dark text-white px-4 py-2 rounded-xl transition-colors shadow-xs">Sign Up</button>
    `;
  } else {
    const initials = user.name.split(' ').map(w => w[0]).join('').slice(0, 2).toUpperCase();
    const isProMode = user.activeMode === 'PRO';
    container.innerHTML = `
      ${pro ? `
        <button onclick="toggleUserMode()" class="hidden sm:inline-flex items-center gap-1.5 text-[11px] font-bold px-3 py-1.5 rounded-full border transition-colors ${isProMode ? 'border-brand bg-violet-50 text-brand' : 'border-border bg-slate-50 text-slate-700 hover:bg-slate-100'}">
          <i data-lucide="repeat" class="w-3 h-3"></i>
          <span>${isProMode ? 'Pro Mode' : 'Customer Mode'}</span>
        </button>
      ` : ''}
      <button onclick="switchScreen('${isProMode ? 'proLeads' : 'orders'}')" title="${isProMode ? 'Lead Feed' : 'Orders'}" class="p-2 text-muted hover:text-dark rounded-full hover:bg-slate-100">
        <i data-lucide="bell" class="w-4 h-4"></i>
      </button>
      <button onclick="switchScreen('account')" class="flex items-center gap-2 pl-1 pr-2.5 py-1 rounded-full border border-border bg-white hover:bg-slate-50 transition-colors">
        <span class="w-7 h-7 rounded-full bg-brand text-white text-[11px] font-bold flex items-center justify-center">${escapeHtml(initials)}</span>
        <span class="hidden lg:inline text-xs font-semibold text-dark">${escapeHtml(user.name.split(' ')[0])}</span>
      </button>
    `;
  }
  lucide.createIcons();
}

function renderBottomNav() {
  const container = document.getElementById('navTabsContainer');
  const user = getCurrentUser();
  const isPro = user && user.activeMode === 'PRO';

  const tabs = isPro ? [
    { id: 'proLeads', label: 'Leads', icon: 'inbox' },
    { id: 'proJobs', label: 'Jobs', icon: 'briefcase' },
    { id: 'proWallet', label: 'Wallet', icon: 'wallet' },
    { id: 'account', label: 'Account', icon: 'user' }
  ] : [
    { id: 'explore', label: 'Explore', icon: 'compass' },
    { id: 'postJob', label: 'Post Job', icon: 'plus-circle' },
    { id: 'orders', label: 'Orders', icon: 'clock' },
    { id: 'account', label: 'Account', icon: 'user' }
  ];

  container.innerHTML = tabs.map(t => {
    const active = currentScreen === t.id;
    return `
      <button onclick="handleNavTap('${t.id}')" class="flex flex-col items-center justify-center ${active ? 'text-brand font-semibold' : 'text-muted hover:text-dark'}">
        <i data-lucide="${t.icon}" class="w-5 h-5 mb-0.5"></i>
        <span class="text-[10px]">${t.label}</span>
      </button>
    `;
  }).join('');
  lucide.createIcons();
}

function handleNavTap(tabId) {
  if (tabId === 'explore') {
    switchScreen('explore');
    return;
  }
  requireAuth(() => switchScreen(tabId));
}

// EXPLORE
function toggleDivisionMenu() {
  document.getElementById('divisionDropdown').classList.toggle('hidden');
}

function setDivision(div) {
  currentDivision = div;
  document.getElementById('currentDivisionText').innerText = div;
  const mobileSel = document.getElementById('mobileDivisionSelect');
  if (mobileSel) mobileSel.value = div;
  const dd = document.getElementById('divisionDropdown');
  if (dd) dd.classList.add('hidden');
  renderPros();
}

function renderCategoryTabs() {
  const cats = [
    { name: 'All', icon: 'layout-grid' },
    { name: 'Plumbing', icon: 'wrench' },
    { name: 'Electrical', icon: 'zap' },
    { name: 'Cleaning', icon: 'sparkles' },
    { name: 'Compound', icon: 'trees' },
    { name: 'Painting', icon: 'paintbrush' }
  ];
  document.getElementById('categoryTabs').innerHTML = cats.map(c => {
    const active = selectedCategory === c.name;
    const count = state.pros.filter(p =>
      p.subscriptionStatus !== 'DISQUALIFIED' &&
      p.subscriptionStatus !== 'FROZEN' &&
      (c.name === 'All' || p.category === c.name)
    ).length;
    return `
      <button onclick="setCategory('${c.name}')" class="flex items-center gap-2 px-3.5 py-2 rounded-full border text-xs font-semibold flex-shrink-0 transition-all ${active ? 'border-brand bg-brand text-white shadow-xs' : 'border-border bg-white text-slate-700 hover:border-slate-300 hover:bg-slate-50'}">
        <i data-lucide="${c.icon}" class="w-3.5 h-3.5"></i>
        <span>${c.name}</span>
        <span class="text-[10px] px-1.5 py-0.5 rounded-full ${active ? 'bg-white/20 text-white' : 'bg-slate-100 text-muted'}">${count}</span>
      </button>
    `;
  }).join('');
  lucide.createIcons();
}

function setCategory(cat) {
  selectedCategory = cat;
  renderCategoryTabs();
  renderPros();
}

function handleSearch(val) {
  searchQuery = val.trim().toLowerCase();
  renderPros();
}

function handleSort(val) {
  sortOrder = val;
  renderPros();
}

function resetAdvancedFilters() {
  if (document.getElementById('filterRating')) document.getElementById('filterRating').value = '0';
  if (document.getElementById('filterMaxPrice')) document.getElementById('filterMaxPrice').value = '999999';
  if (document.getElementById('filterReviewSearch')) document.getElementById('filterReviewSearch').value = '';
  if (document.getElementById('searchInput')) document.getElementById('searchInput').value = '';
  searchQuery = '';
  selectedCategory = 'All';
  setDivision('Kampala');
}

function renderPros() {
  renderCategoryTabs();
  const minRating = Number(document.getElementById('filterRating')?.value || 0);
  const maxPrice = Number(document.getElementById('filterMaxPrice')?.value || 999999);
  const reviewSearch = (document.getElementById('filterReviewSearch')?.value || '').trim().toLowerCase();

  let filtered = state.pros.filter(p => {
    if (p.subscriptionStatus === 'DISQUALIFIED' || p.subscriptionStatus === 'FROZEN') return false;
    if (selectedCategory !== 'All' && p.category !== selectedCategory) return false;
    if (currentDivision !== 'Kampala') {
      const covers = (p.divisions || []).includes(currentDivision) || p.baseLocation.toLowerCase().includes(currentDivision.toLowerCase());
      if (!covers) return false;
    }
    if (p.rating < minRating) return false;
    if (p.baseRateUgx > maxPrice) return false;

    if (searchQuery) {
      const blob = (p.businessName + ' ' + p.category + ' ' + p.bio + ' ' + p.baseLocation).toLowerCase();
      if (!blob.includes(searchQuery)) return false;
    }

    if (reviewSearch) {
      const reviewBlob = (p.reviews || []).map(r => r.author + ' ' + r.neighborhood + ' ' + r.text).join(' ').toLowerCase();
      const matchBio = (p.businessName + ' ' + p.bio + ' ' + p.category).toLowerCase();
      if (!reviewBlob.includes(reviewSearch) && !matchBio.includes(reviewSearch)) return false;
    }

    return true;
  });

  if (sortOrder === 'rate') filtered.sort((a, b) => a.baseRateUgx - b.baseRateUgx);
  else filtered.sort((a, b) => b.rating - a.rating);

  document.getElementById('resultsCount').innerText = `${filtered.length} verified pros in ${currentDivision}`;
  const list = document.getElementById('prosList');

  if (!filtered.length) {
    list.innerHTML = `
      <div class="sm:col-span-2 bg-white border border-border rounded-2xl p-10 text-center space-y-2">
        <p class="text-sm font-bold text-dark">No pros match your filters</p>
        <p class="text-xs text-muted">Try resetting filters or selecting "Kampala (All)".</p>
        <button onclick="resetAdvancedFilters()" class="mt-2 inline-flex items-center px-4 py-2 rounded-xl bg-brand text-white text-xs font-bold">Reset Filters</button>
      </div>`;
    return;
  }

  list.innerHTML = filtered.map(pro => {
    const initials = pro.businessName.split(' ').map(w => w[0]).join('').slice(0, 2).toUpperCase();
    return `
      <article onclick="openProProfile('${pro.id}')" class="pro-card bg-white border border-border rounded-2xl overflow-hidden cursor-pointer flex flex-col">
        <div class="h-36 w-full bg-slate-200 relative overflow-hidden">
          <img src="${pro.workPhoto}" alt="${escapeHtml(pro.businessName)}" class="w-full h-full object-cover" onerror="this.style.display='none'" />
          <div class="absolute inset-0 bg-gradient-to-t from-slate-950/60 via-transparent to-transparent"></div>
          <div class="absolute top-3 left-3 flex items-center gap-1.5">
            <span class="bg-white/95 backdrop-blur-xs text-dark text-[11px] font-bold px-2.5 py-1 rounded-full shadow-xs">${escapeHtml(pro.category)}</span>
          </div>
          <div class="absolute top-3 right-3">
            <span class="bg-slate-950/75 backdrop-blur-xs text-white text-[11px] font-semibold px-2.5 py-1 rounded-full">⚡ ~${pro.avgResponseMins || 15}m reply</span>
          </div>
          <div class="absolute bottom-3 left-3 right-3 flex items-center justify-between text-white">
            <span class="text-xs font-semibold flex items-center gap-1">
              <i data-lucide="map-pin" class="w-3.5 h-3.5 text-violet-300"></i>
              ${escapeHtml(pro.baseLocation)}
            </span>
            <span class="text-xs font-bold bg-black/50 px-2 py-0.5 rounded-full">★ ${pro.rating.toFixed(1)} (${pro.reviewCount})</span>
          </div>
        </div>

        <div class="p-4 flex-1 flex flex-col justify-between space-y-3">
          <div>
            <div class="flex items-start gap-3">
              <div class="w-10 h-10 rounded-full bg-violet-50 border border-violet-200 flex items-center justify-center text-xs font-bold text-brand flex-shrink-0">${escapeHtml(initials)}</div>
              <div class="min-w-0 flex-1">
                <div class="flex items-center gap-1.5">
                  <h3 class="text-sm font-bold text-dark truncate">${escapeHtml(pro.businessName)}</h3>
                  <i data-lucide="check-circle-2" class="w-4 h-4 text-success flex-shrink-0"></i>
                </div>
                <span class="text-[11px] text-muted block truncate">${escapeHtml(pro.tradeLicenseLabel)} · ${pro.experienceYears} yrs exp</span>
              </div>
            </div>
            <p class="text-xs text-slate-600 mt-3 leading-relaxed line-clamp-2">${escapeHtml(pro.bio)}</p>
          </div>

          <div class="pt-3 border-t border-slate-100 flex items-center justify-between gap-2">
            <div class="text-xs text-dark">
              <span class="text-muted block text-[10px]">Starting from</span>
              <span class="font-extrabold text-sm">${formatUgx(pro.baseRateUgx)}</span>
              <span class="text-muted text-[11px]">/ ${escapeHtml(pro.rateLabel)}</span>
            </div>
            <button type="button" onclick="event.stopPropagation(); openProProfile('${pro.id}')" class="bg-brand hover:bg-brand-dark text-white text-xs font-bold px-4 py-2 rounded-xl transition-colors">
              View &amp; Book
            </button>
          </div>
        </div>
      </article>
    `;
  }).join('');
  lucide.createIcons();
}

// 3-STEP GUIDED SERVICE MATCHER
function openMatcher() {
  matcherState = {
    step: 1,
    category: selectedCategory === 'All' ? 'Plumbing' : selectedCategory,
    issue: '',
    title: '',
    description: '',
    photo: null,
    division: currentDivision === 'Kampala' ? 'Nakawa' : currentDivision,
    neighborhood: '',
    timing: 'TODAY',
    budgetUgx: 120000,
    requestedProIds: []
  };
  switchScreen('matcher');
  renderMatcher();
}

function matcherBack() {
  if (matcherState.step > 1) {
    matcherState.step--;
    renderMatcher();
  } else {
    switchScreen('explore');
  }
}

function renderMatcher() {
  const stepTitles = {
    1: 'Step 1 of 3 · Project details',
    2: 'Step 2 of 3 · Location & timing',
    3: 'Step 3 of 3 · Matched verified pros'
  };
  document.getElementById('matcherStepTitle').innerText = stepTitles[matcherState.step];
  document.getElementById('matcherProgressBar').style.width = (matcherState.step * 33.33) + '%';

  const body = document.getElementById('matcherBody');
  const issuePresets = {
    Plumbing: ['Pipe / Tap Leak', 'Water Tank Issue', 'Booster Pump', 'Blocked Drain'],
    Electrical: ['Yaka / Breaker Trip', 'Solar Inverter', 'Socket / Wiring', 'Security Lights'],
    Cleaning: ['Deep Home Clean', 'Move-In / Out', 'Sofa / Carpet', 'Post-Construction'],
    Compound: ['Lawn Mowing', 'Hedge Trimming', 'Tree Pruning', 'Compound Cleanup'],
    Painting: ['Interior Rooms', 'Exterior Wall', 'Damp Proofing', 'Touch-Up']
  };

  if (matcherState.step === 1) {
    const presets = issuePresets[matcherState.category] || issuePresets.Plumbing;
    if (!matcherState.issue) matcherState.issue = presets[0];

    body.innerHTML = `
      <div class="bg-white border border-border rounded-2xl p-5 space-y-4">
        <label class="text-sm font-bold text-dark block">What category fits best?</label>
        <div class="grid grid-cols-2 sm:grid-cols-5 gap-2.5">
          ${['Plumbing','Electrical','Cleaning','Compound','Painting'].map(c => `
            <button type="button" onclick="matcherState.category='${c}'; matcherState.issue=''; renderMatcher()" class="py-2.5 px-3 rounded-xl border text-xs font-semibold transition-colors ${matcherState.category === c ? 'border-brand bg-violet-50 text-brand' : 'border-border text-slate-700 hover:bg-slate-50'}">${c}</button>
          `).join('')}
        </div>
      </div>

      <div class="bg-white border border-border rounded-2xl p-5 space-y-4">
        <label class="text-sm font-bold text-dark block">What specifically needs work?</label>
        <div class="flex flex-wrap gap-2">
          ${presets.map(iss => `
            <button type="button" onclick="matcherState.issue='${iss}'; renderMatcher()" class="px-3.5 py-2 rounded-full border text-xs font-semibold transition-colors ${matcherState.issue === iss ? 'border-brand bg-violet-50 text-brand' : 'border-border text-slate-700 hover:bg-slate-50'}">${iss}</button>
          `).join('')}
        </div>
        <div>
          <label class="text-xs font-semibold text-dark block mb-1.5">Additional notes</label>
          <textarea id="matcherDescInput" oninput="matcherState.description=this.value" rows="3" placeholder="Briefly describe what is happening..." class="w-full bg-slate-50 border border-border rounded-xl p-3 text-xs sm:text-sm text-dark resize-none focus:outline-none focus:border-brand focus:bg-white">${escapeHtml(matcherState.description)}</textarea>
        </div>
      </div>

      <button type="button" onclick="matcherGoStep2()" class="w-full bg-brand hover:bg-brand-dark text-white font-bold py-3.5 rounded-xl text-xs sm:text-sm transition-colors">
        Continue to Location &amp; Timing
      </button>
    `;
  } else if (matcherState.step === 2) {
    body.innerHTML = `
      <div class="bg-white border border-border rounded-2xl p-5 space-y-4">
        <label class="text-sm font-bold text-dark block">Where in Kampala?</label>
        <div class="grid sm:grid-cols-2 gap-3">
          <select id="matcherDivSelect" onchange="matcherState.division=this.value" class="bg-slate-50 border border-border rounded-xl px-3.5 py-2.5 text-xs sm:text-sm text-dark">
            ${['Nakawa','Central','Makindye','Kawempe','Rubaga'].map(d => `<option value="${d}" ${matcherState.division === d ? 'selected' : ''}>${d}</option>`).join('')}
          </select>
          <input type="text" id="matcherNeighInput" value="${escapeHtml(matcherState.neighborhood)}" oninput="matcherState.neighborhood=this.value" placeholder="Neighborhood (e.g. Ntinda)" class="bg-slate-50 border border-border rounded-xl px-3.5 py-2.5 text-xs sm:text-sm text-dark" />
        </div>

        <label class="text-sm font-bold text-dark block pt-2">When do you need it?</label>
        <div class="grid grid-cols-3 gap-2.5">
          ${[['TODAY','Today'],['THIS_WEEK','This week'],['FLEXIBLE','Flexible']].map(([val, lbl]) => `
            <button type="button" onclick="matcherState.timing='${val}'; renderMatcher()" class="py-2.5 rounded-xl border text-xs font-semibold ${matcherState.timing === val ? 'border-brand bg-violet-50 text-brand' : 'border-border text-slate-700 hover:bg-slate-50'}">${lbl}</button>
          `).join('')}
        </div>

        <div>
          <label class="text-xs font-bold text-dark block mb-1.5">Target Budget (UGX)</label>
          <input type="number" value="${matcherState.budgetUgx}" oninput="matcherState.budgetUgx=Number(this.value)||0" class="w-full bg-slate-50 border border-border rounded-xl px-3.5 py-2.5 text-xs sm:text-sm text-dark" />
        </div>
      </div>

      <button type="button" onclick="matcherGoStep3()" class="w-full bg-brand hover:bg-brand-dark text-white font-bold py-3.5 rounded-xl text-xs sm:text-sm transition-colors">
        See Matching Pros
      </button>
    `;
  } else {
    const matches = state.pros.filter(p => p.category === matcherState.category && p.subscriptionStatus !== 'DISQUALIFIED' && p.subscriptionStatus !== 'FROZEN');
    body.innerHTML = `
      <div class="bg-white border border-border rounded-2xl p-5 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div>
          <span class="text-sm font-bold text-dark block">${matches.length} ${matcherState.category} pros available near ${escapeHtml(matcherState.neighborhood || matcherState.division)}</span>
          <p class="text-xs text-muted mt-0.5">Request quotes directly below, or broadcast to all matching pros.</p>
        </div>
        <button type="button" onclick="matcherPublishBroadcast()" class="border border-brand text-brand hover:bg-violet-50 font-bold py-2.5 px-4 rounded-xl text-xs flex-shrink-0 transition-colors">
          Broadcast to All
        </button>
      </div>

      <div class="space-y-3">
        ${matches.map(p => {
          const requested = matcherState.requestedProIds.includes(p.id);
          return `
            <div class="bg-white border border-border rounded-2xl p-4 flex items-center justify-between gap-4">
              <div class="min-w-0">
                <div class="flex items-center gap-1.5">
                  <span class="text-sm font-bold text-dark truncate">${escapeHtml(p.businessName)}</span>
                  <i data-lucide="check-circle-2" class="w-4 h-4 text-success flex-shrink-0"></i>
                </div>
                <span class="text-xs text-muted block mt-0.5">★ ${p.rating.toFixed(1)} (${p.reviewCount}) · ${escapeHtml(p.baseLocation)} · Est. from ${formatUgx(p.baseRateUgx)}</span>
              </div>
              <button type="button" onclick="matcherRequestSinglePro('${p.id}')" ${requested ? 'disabled' : ''} class="px-4 py-2 rounded-xl text-xs font-bold flex-shrink-0 transition-colors ${requested ? 'bg-emerald-50 text-success border border-emerald-200' : 'bg-brand hover:bg-brand-dark text-white'}">
                ${requested ? 'Requested' : 'Request Quote'}
              </button>
            </div>
          `;
        }).join('')}
      </div>
    `;
  }
  lucide.createIcons();
}

function matcherGoStep2() {
  matcherState.step = 2;
  renderMatcher();
}

function matcherGoStep3() {
  if (!matcherState.neighborhood.trim()) matcherState.neighborhood = matcherState.division;
  matcherState.step = 3;
  renderMatcher();
}

function createMatchedJob(targetProId = null) {
  const user = getCurrentUser();
  const job = {
    id: 'job_' + Date.now(),
    customerId: user.id,
    customerName: user.name,
    category: matcherState.category,
    title: matcherState.issue + ' in ' + matcherState.neighborhood,
    description: matcherState.description || (matcherState.issue + ' request submitted via Fixjob matcher.'),
    photo: matcherState.photo,
    division: matcherState.division,
    neighborhood: matcherState.neighborhood,
    timing: matcherState.timing,
    budgetUgx: matcherState.budgetUgx,
    targetProId,
    status: 'OPEN',
    createdAt: Date.now()
  };
  state.jobs.unshift(job);
  saveState();
  return job;
}

function matcherRequestSinglePro(proId) {
  requireAuth(() => {
    if (!matcherState.requestedProIds.includes(proId)) {
      createMatchedJob(proId);
      matcherState.requestedProIds.push(proId);
      showToast('Quote request sent to pro.');
      renderMatcher();
    }
  });
}

function matcherPublishBroadcast() {
  requireAuth(() => {
    createMatchedJob(null);
    showToast('Job request posted to all matching Kampala pros.');
    activeOrdersTab = 'quotes';
    switchScreen('orders');
  });
}

// PRO PROFILE
function openProProfile(proId, serviceId = null) {
  selectedProId = proId;
  const pro = state.pros.find(p => p.id === proId) || state.pros[0];
  selectedServiceId = serviceId || pro.services[0].id;
  const selectedSvc = pro.services.find(s => s.id === selectedServiceId) || pro.services[0];

  const content = document.getElementById('profileContent');
  content.innerHTML = `
    <div class="grid lg:grid-cols-12 gap-6 items-start">
      <div class="lg:col-span-8 space-y-5">
        <div class="w-full aspect-[16/9] rounded-2xl overflow-hidden bg-slate-200 relative border border-border">
          <img src="${pro.workPhoto}" class="w-full h-full object-cover" onerror="this.style.display='none'" />
          <div class="absolute bottom-3 left-3 bg-black/70 backdrop-blur-xs text-white text-xs font-semibold px-3 py-1 rounded-full">${escapeHtml(pro.category)} · ${escapeHtml(pro.baseLocation)}</div>
        </div>

        <div class="bg-white border border-border rounded-2xl p-5 space-y-3">
          <div class="flex flex-wrap items-center justify-between gap-2">
            <div class="flex items-center gap-2">
              <h1 class="text-lg sm:text-xl font-extrabold text-dark">${escapeHtml(pro.businessName)}</h1>
              <i data-lucide="check-circle-2" class="w-5 h-5 text-success flex-shrink-0"></i>
            </div>
            <span class="text-xs font-bold bg-amber-50 text-amber-700 border border-amber-200 px-3 py-1 rounded-full">★ ${pro.rating.toFixed(1)} (${pro.reviewCount} reviews)</span>
          </div>
          <p class="text-xs sm:text-sm text-muted">${pro.experienceYears} yrs experience · ${escapeHtml(pro.tradeLicenseLabel)} · Covers ${(pro.divisions || []).join(', ')}</p>
          <p class="text-xs sm:text-sm text-slate-700 leading-relaxed pt-1">${escapeHtml(pro.bio)}</p>
        </div>

        <div class="bg-white border border-border rounded-2xl p-5">
          <h2 class="text-sm font-bold text-dark mb-3">Standard Rates (Select a service to book)</h2>
          <div class="space-y-2" id="profileServicesList">
            ${pro.services.map(svc => {
              const sel = svc.id === selectedServiceId;
              return `
                <div onclick="selectProfileService('${svc.id}')" class="p-3.5 cursor-pointer flex items-start justify-between gap-4 rounded-xl border transition-all ${sel ? 'border-brand bg-violet-50/70' : 'border-border hover:bg-slate-50'}">
                  <div>
                    <h3 class="text-xs sm:text-sm font-bold text-dark">${escapeHtml(svc.title)}</h3>
                    <p class="text-xs text-muted mt-0.5">${escapeHtml(svc.desc)}</p>
                  </div>
                  <div class="text-right flex-shrink-0">
                    <span class="text-xs sm:text-sm font-extrabold text-dark block">${formatUgx(svc.price)}</span>
                    <span class="text-[11px] text-muted">${escapeHtml(svc.unit)}</span>
                  </div>
                </div>
              `;
            }).join('')}
          </div>
        </div>

        <div class="bg-white border border-border rounded-2xl p-5">
          <h2 class="text-sm font-bold text-dark mb-3">Customer Reviews (${pro.reviews.length})</h2>
          ${pro.reviews.length ? pro.reviews.map(r => `
            <div class="py-3 border-t border-slate-100 first:border-t-0">
              <div class="flex justify-between text-xs">
                <span class="font-bold text-dark">${escapeHtml(r.author)} · <span class="font-normal text-muted">${escapeHtml(r.neighborhood)}</span></span>
                <span class="font-bold text-amber-600">★ ${r.rating}.0</span>
              </div>
              <p class="text-xs sm:text-sm text-slate-600 mt-1.5 leading-relaxed">${escapeHtml(r.text)}</p>
            </div>
          `).join('') : '<p class="text-xs text-muted">No reviews yet.</p>'}
        </div>
      </div>

      <!-- Sticky Desktop Action Sidebar -->
      <aside class="hidden md:block lg:col-span-4 lg:sticky lg:top-24 bg-white border border-border rounded-2xl p-5 space-y-4 shadow-xs">
        <div>
          <span class="text-[11px] font-semibold text-muted uppercase tracking-wider">Selected Service</span>
          <h3 class="text-sm font-bold text-dark mt-1">${escapeHtml(selectedSvc.title)}</h3>
          <p class="text-2xl font-extrabold text-brand mt-1">${formatUgx(selectedSvc.price)} <span class="text-xs font-medium text-muted">/ ${escapeHtml(selectedSvc.unit)}</span></p>
        </div>

        <div class="bg-slate-50 border border-border rounded-xl p-3 flex items-start gap-2 text-xs text-muted">
          <i data-lucide="shield-check" class="w-4 h-4 text-success flex-shrink-0 mt-0.5"></i>
          <span>Protected by Fixjob MoMo Escrow. Funds are released only when you confirm completion.</span>
        </div>

        <div class="space-y-2.5">
          <button onclick="openBookingFromProfile()" class="w-full bg-brand hover:bg-brand-dark text-white text-xs sm:text-sm font-bold py-3.5 px-4 rounded-xl flex items-center justify-between transition-colors">
            <span>Book Visit · ${formatUgx(selectedSvc.price)}</span>
            <i data-lucide="chevron-right" class="w-4 h-4"></i>
          </button>
          <button onclick="requestQuoteFromProfile()" class="w-full border border-border hover:bg-slate-50 text-dark text-xs sm:text-sm font-semibold py-3 px-4 rounded-xl transition-colors">
            Request Custom Quote
          </button>
        </div>
      </aside>
    </div>
  `;

  updateProfileBookBtn();
  switchScreen('profile');
}

function selectProfileService(svcId) {
  openProProfile(selectedProId, svcId);
}

function updateProfileBookBtn() {
  const pro = state.pros.find(p => p.id === selectedProId);
  const svc = pro.services.find(s => s.id === selectedServiceId) || pro.services[0];
  const mobileBtn = document.getElementById('bookVisitBtnTextMobile');
  if (mobileBtn) mobileBtn.innerText = `Book Visit · ${formatUgx(svc.price)}`;
}

function shareProLink() {
  showToast('Profile link copied for sharing.');
}

function requestQuoteFromProfile() {
  const pro = state.pros.find(p => p.id === selectedProId);
  postJobCategory = pro.category;
  requireAuth(() => switchScreen('postJob'));
}

function openBookingFromProfile() {
  requireAuth(() => {
    const pro = state.pros.find(p => p.id === selectedProId);
    const svc = pro.services.find(s => s.id === selectedServiceId) || pro.services[0];
    openCheckout({
      type: 'DIRECT',
      proId: pro.id,
      title: svc.title,
      amountUgx: svc.price
    });
  });
}

// POST A JOB
function renderPostJobCategories() {
  const cats = [
    { label: 'Plumbing', icon: 'wrench' },
    { label: 'Electrical', icon: 'zap' },
    { label: 'Cleaning', icon: 'sparkles' },
    { label: 'Compound', icon: 'trees' },
    { label: 'Painting', icon: 'paintbrush' },
    { label: 'Movers', icon: 'truck' }
  ];
  document.getElementById('postJobCategoryGrid').innerHTML = cats.map(c => {
    const active = postJobCategory === c.label;
    return `
      <button type="button" onclick="selectPostCat('${c.label}')" class="flex flex-col items-center justify-center p-3 rounded-xl border text-center transition-colors ${active ? 'border-brand bg-violet-50 text-brand font-bold' : 'border-border text-slate-700 bg-white hover:bg-slate-50'}">
        <i data-lucide="${c.icon}" class="w-4 h-4 mb-1.5"></i>
        <span class="text-xs">${c.label}</span>
      </button>
    `;
  }).join('');
  lucide.createIcons();
}

function selectPostCat(cat) {
  postJobCategory = cat;
  renderPostJobCategories();
}

function selectTiming(val) {
  postJobTiming = val;
  ['TODAY', 'THIS_WEEK', 'FLEXIBLE'].forEach(t => {
    const el = document.getElementById('timing_' + t);
    if (el) {
      el.className = t === val
        ? 'timing-btn py-2.5 px-2 rounded-xl border text-xs font-semibold border-brand bg-violet-50 text-brand'
        : 'timing-btn py-2.5 px-2 rounded-xl border text-xs font-medium border-border text-slate-600 bg-white';
    }
  });
}

function handlePostJobPhoto(input) {
  const file = input.files && input.files[0];
  if (!file) return;
  const reader = new FileReader();
  reader.onload = e => {
    postJobPhotoData = e.target.result;
    document.getElementById('postJobPhotoImg').src = postJobPhotoData;
    document.getElementById('postJobPhotoPreview').classList.remove('hidden');
  };
  reader.readAsDataURL(file);
}

function clearPostJobPhoto() {
  postJobPhotoData = null;
  document.getElementById('postJobPhotoPreview').classList.add('hidden');
}

function handlePostJobSubmit(e) {
  e.preventDefault();
  requireAuth(() => {
    const user = getCurrentUser();
    const title = document.getElementById('jobTitle').value.trim();
    const desc = document.getElementById('jobDesc').value.trim();
    const division = document.getElementById('jobDivision').value;
    const neighborhood = document.getElementById('jobNeighborhood').value.trim();
    const budget = Number(document.getElementById('jobBudget').value) || 0;

    state.jobs.unshift({
      id: 'job_' + Date.now(),
      customerId: user.id,
      customerName: user.name,
      category: postJobCategory,
      title,
      description: desc,
      photo: postJobPhotoData,
      division,
      neighborhood,
      timing: postJobTiming,
      budgetUgx: budget,
      targetProId: null,
      status: 'OPEN',
      createdAt: Date.now()
    });
    saveState();

    document.getElementById('jobTitle').value = '';
    document.getElementById('jobDesc').value = '';
    document.getElementById('jobNeighborhood').value = '';
    document.getElementById('jobBudget').value = '';
    clearPostJobPhoto();

    showToast('Job request posted to Kampala pros.');
    activeOrdersTab = 'quotes';
    switchScreen('orders');
  });
}

// CUSTOMER ORDERS & QUOTES
function setOrdersTab(tab) {
  activeOrdersTab = tab;
  ['active', 'quotes', 'history'].forEach(t => {
    const el = document.getElementById('tab' + t.charAt(0).toUpperCase() + t.slice(1) + 'Orders');
    if (el) el.className = t === tab ? 'orders-tab pb-3 border-b-2 border-brand text-brand' : 'orders-tab pb-3 border-b-2 border-transparent text-muted hover:text-dark';
  });
  renderOrdersScreen();
}

function renderOrdersScreen() {
  const user = getCurrentUser();
  const container = document.getElementById('ordersTabContent');
  if (!user) return;

  if (activeOrdersTab === 'active') {
    const activeBookings = state.bookings.filter(b => b.customerId === user.id && b.status !== 'COMPLETED');
    if (!activeBookings.length) {
      container.innerHTML = `<div class="bg-white border border-border rounded-2xl p-10 text-center"><p class="text-sm font-bold text-dark">No active bookings</p><p class="text-xs text-muted mt-1">Book a pro or accept a quote to see ongoing jobs here.</p></div>`;
      return;
    }
    container.innerHTML = activeBookings.map(b => {
      const pro = state.pros.find(p => p.id === b.proId);
      const statusLabel = { BOOKED: 'Booked', EN_ROUTE: 'Pro en route', IN_PROGRESS: 'Working', PENDING_CONFIRMATION: 'Confirm completion' }[b.status] || b.status;
      return `
        <div class="bg-white border border-border rounded-2xl p-4 sm:p-5 space-y-3">
          <div class="flex items-start justify-between gap-3">
            <div>
              <h3 class="text-sm font-bold text-dark">${escapeHtml(b.title)}</h3>
              <span class="text-xs text-muted block mt-0.5">${escapeHtml(pro ? pro.businessName : 'Pro')} · ${escapeHtml(b.scheduledTime)} · ${escapeHtml(b.address)}</span>
            </div>
            <span class="text-xs font-bold text-success bg-emerald-50 border border-emerald-200 px-2.5 py-1 rounded-full flex items-center gap-1.5 flex-shrink-0"><span class="w-1.5 h-1.5 rounded-full bg-success"></span><span>${statusLabel}</span></span>
          </div>
          <div class="pt-3 border-t border-slate-100 flex items-center justify-between">
            <span class="text-xs text-muted">Escrow Held: <strong class="text-dark">${formatUgx(b.totalAmountUgx)}</strong></span>
            <button onclick="openJobDetail('${b.id}')" class="bg-brand hover:bg-brand-dark text-white text-xs font-bold px-4 py-2 rounded-xl transition-colors">Track &amp; Chat</button>
          </div>
        </div>
      `;
    }).join('');
  } else if (activeOrdersTab === 'quotes') {
    const myOpenJobs = state.jobs.filter(j => j.customerId === user.id && j.status === 'OPEN');
    if (!myOpenJobs.length) {
      container.innerHTML = `<div class="bg-white border border-border rounded-2xl p-10 text-center"><p class="text-sm font-bold text-dark">No open job requests</p><p class="text-xs text-muted mt-1">Post a job to receive quotes from verified pros.</p></div>`;
      return;
    }
    container.innerHTML = myOpenJobs.map(job => {
      const jobQuotes = state.quotes
        .filter(q => q.jobId === job.id && q.status === 'PENDING')
        .sort((a, b) => scoreQuoteForWinRank(b) - scoreQuoteForWinRank(a));
      return `
        <div class="bg-white border border-border rounded-2xl p-5 space-y-3">
          <div class="flex items-start justify-between gap-3">
            <div>
              <h3 class="text-sm font-bold text-dark">${escapeHtml(job.title)}</h3>
              <span class="text-xs text-muted">${escapeHtml(job.neighborhood)}, ${escapeHtml(job.division)} · ${jobQuotes.length} of ${LEAD_PRICING.maxQuotesPerLead} pro quote(s)</span>
            </div>
            <span class="text-xs font-semibold bg-slate-100 text-slate-700 px-2.5 py-1 rounded-full">${escapeHtml(job.category)}</span>
          </div>
          ${jobQuotes.length ? `
            <div class="divide-y divide-slate-100 border-t border-slate-100">
              ${jobQuotes.map((q, idx) => {
                const pro = state.pros.find(p => p.id === q.proId);
                const respMins = q.responseMinutes || (pro ? pro.avgResponseMins : 20);
                const isTopRanked = idx === 0 && jobQuotes.length > 1;
                const isFast = respMins <= 20;
                return `
                  <div class="pt-3.5 pb-2 space-y-2">
                    <div class="flex items-start justify-between gap-3">
                      <div>
                        <div class="flex items-center flex-wrap gap-1.5">
                          <span class="text-xs sm:text-sm font-bold text-dark">${escapeHtml(pro ? pro.businessName : 'Pro')}</span>
                          ${isTopRanked ? `<span class="text-[10px] font-bold bg-violet-50 text-brand border border-violet-200 px-2 py-0.5 rounded-full">Top Match</span>` : ''}
                          ${isFast ? `<span class="text-[10px] font-semibold bg-emerald-50 text-success border border-emerald-200 px-2 py-0.5 rounded-full">Fast · ${respMins}m</span>` : ''}
                        </div>
                        <span class="text-xs text-muted block mt-0.5">★ ${pro ? pro.rating.toFixed(1) : '5.0'} (${pro ? pro.reviewCount : 0}) · ${escapeHtml(q.arrivalEta)} · ${escapeHtml(q.warranty)}</span>
                      </div>
                      <span class="text-sm font-extrabold text-dark flex-shrink-0">${formatUgx(q.amountUgx)}</span>
                    </div>
                    <p class="text-xs text-slate-600 leading-relaxed">${escapeHtml(q.note)}</p>
                    <div class="flex justify-end pt-1">
                      <button onclick="acceptQuote('${q.id}')" class="bg-brand hover:bg-brand-dark text-white text-xs font-bold px-4 py-2 rounded-xl transition-colors">Accept &amp; Pay</button>
                    </div>
                  </div>
                `;
              }).join('')}
            </div>
          ` : `<p class="text-xs text-muted pt-3 border-t border-slate-100">Waiting for Kampala pros to unlock &amp; quote. Switch to Pro Mode to respond as a pro!</p>`}
        </div>
      `;
    }).join('');
  } else {
    const past = state.bookings.filter(b => b.customerId === user.id && b.status === 'COMPLETED');
    if (!past.length) {
      container.innerHTML = `<div class="bg-white border border-border rounded-2xl p-10 text-center"><p class="text-sm font-bold text-dark">No past orders yet</p></div>`;
      return;
    }
    container.innerHTML = past.map(b => {
      const pro = state.pros.find(p => p.id === b.proId);
      return `
        <div onclick="openJobDetail('${b.id}')" class="bg-white border border-border rounded-2xl p-4 sm:p-5 cursor-pointer hover:border-slate-300 flex items-center justify-between">
          <div>
            <h3 class="text-sm font-bold text-dark">${escapeHtml(b.title)}</h3>
            <span class="text-xs text-muted">${escapeHtml(pro ? pro.businessName : '')} · Completed</span>
          </div>
          <span class="text-sm font-extrabold text-dark">${formatUgx(b.totalAmountUgx)}</span>
        </div>
      `;
    }).join('');
  }
  lucide.createIcons();
}

function acceptQuote(quoteId) {
  const q = state.quotes.find(x => x.id === quoteId);
  const job = state.jobs.find(j => j.id === q.jobId);
  openCheckout({
    type: 'QUOTE',
    proId: q.proId,
    title: job.title,
    amountUgx: q.amountUgx,
    quoteId: q.id,
    jobId: job.id,
    defaultAddress: job.neighborhood + ', ' + job.division
  });
}

// CHECKOUT & MOMO
function openCheckout(ctx) {
  checkoutContext = ctx;
  const pro = state.pros.find(p => p.id === ctx.proId);
  const user = getCurrentUser();
  const escrow = Math.round(ctx.amountUgx * 0.05);
  const total = ctx.amountUgx + escrow;

  document.getElementById('checkoutTitle').innerText = ctx.title;
  document.getElementById('checkoutProName').innerText = pro ? pro.businessName : 'Verified Pro';
  document.getElementById('checkoutDate').value = new Date().toISOString().split('T')[0];
  document.getElementById('checkoutAddress').value = ctx.defaultAddress || (user.neighborhood + ', ' + user.division);
  document.getElementById('checkoutPhone').value = user.phone.replace('+256', '');
  document.getElementById('breakdownService').innerText = formatUgx(ctx.amountUgx);
  document.getElementById('breakdownEscrow').innerText = formatUgx(escrow);
  document.getElementById('breakdownTotal').innerText = formatUgx(total);
  document.getElementById('payBtnLabel').innerText = `Pay ${formatUgx(total)} via MoMo`;
  selectMomoProvider(user.momoProvider || 'MTN');
  switchScreen('checkout');
}

function selectMomoProvider(provider) {
  checkoutProvider = provider;
  document.getElementById('provider_MTN').className = provider === 'MTN'
    ? 'p-3 rounded-xl border text-xs font-semibold border-brand bg-violet-50 text-brand'
    : 'p-3 rounded-xl border text-xs font-medium border-border bg-white text-slate-700';
  document.getElementById('provider_AIRTEL').className = provider === 'AIRTEL'
    ? 'p-3 rounded-xl border text-xs font-semibold border-brand bg-violet-50 text-brand'
    : 'p-3 rounded-xl border text-xs font-medium border-border bg-white text-slate-700';
}

function handleTriggerMomoPin(e) {
  e.preventDefault();
  const phone = document.getElementById('checkoutPhone').value.trim();
  document.getElementById('momoPinDesc').innerText = `Enter ${checkoutProvider} PIN for +256${phone} to authorize escrow.`;
  document.getElementById('momoPinModal').classList.remove('hidden');
}

function closeMomoPinModal() {
  document.getElementById('momoPinModal').classList.add('hidden');
}

function confirmMomoPayment() {
  const user = getCurrentUser();
  const pro = state.pros.find(p => p.id === checkoutContext.proId);
  const serviceAmount = checkoutContext.amountUgx;
  const escrowFee = Math.round(serviceAmount * 0.05);
  const total = serviceAmount + escrowFee;

  const bookingId = 'bk_' + Date.now();
  const booking = {
    id: bookingId,
    customerId: user.id,
    customerName: user.name,
    customerPhone: user.phone,
    proId: pro.id,
    title: checkoutContext.title,
    scheduledDate: document.getElementById('checkoutDate').value,
    scheduledTime: document.getElementById('checkoutTime').value,
    address: document.getElementById('checkoutAddress').value.trim(),
    landmarkNote: document.getElementById('checkoutLandmark').value.trim(),
    serviceAmountUgx: serviceAmount,
    escrowFeeUgx: escrowFee,
    totalAmountUgx: total,
    momoProvider: checkoutProvider,
    momoPhone: '+256' + document.getElementById('checkoutPhone').value.trim(),
    status: 'BOOKED',
    escrowStatus: 'HELD',
    reviewed: false,
    messages: [
      {
        id: 'msg_sys_1',
        senderId: 'SYSTEM',
        text: `Booking confirmed. ${formatUgx(total)} held in Fixjob Escrow.`,
        time: 'Just now'
      },
      {
        id: 'msg_pro_1',
        senderId: pro.userId,
        text: `Hello ${user.name.split(' ')[0]}, I received your booking for ${document.getElementById('checkoutAddress').value.trim()}. Preparing my tools now.`,
        time: 'Just now'
      }
    ]
  };

  state.bookings.unshift(booking);
  pro.escrowBalanceUgx = (pro.escrowBalanceUgx || 0) + serviceAmount;

  if (checkoutContext.type === 'QUOTE') {
    const job = state.jobs.find(j => j.id === checkoutContext.jobId);
    if (job) job.status = 'BOOKED';
    state.quotes.forEach(q => {
      if (q.jobId === checkoutContext.jobId) {
        q.status = q.id === checkoutContext.quoteId ? 'ACCEPTED' : 'DECLINED';
      }
    });
  }

  saveState();
  closeMomoPinModal();
  showToast('Escrow funded. Booking confirmed!');
  openJobDetail(bookingId);
}

// ACTIVE JOB & CHAT
function openJobDetail(bookingId) {
  activeBookingId = bookingId;
  switchScreen('jobDetail');
  renderJobDetail();
}

function exitJobDetail() {
  const user = getCurrentUser();
  if (user && user.activeMode === 'PRO') switchScreen('proJobs');
  else switchScreen('orders');
}

function renderJobDetail() {
  const b = state.bookings.find(x => x.id === activeBookingId);
  if (!b) return;
  const user = getCurrentUser();
  const pro = state.pros.find(p => p.id === b.proId);
  const isProViewing = user && user.activeMode === 'PRO';

  document.getElementById('jobDetailCounterparty').innerText = isProViewing ? b.customerName : (pro ? pro.businessName : 'Pro');
  document.getElementById('jobDetailTitle').innerText = b.title;

  const stageMap = { BOOKED: 1, EN_ROUTE: 2, IN_PROGRESS: 3, PENDING_CONFIRMATION: 4, COMPLETED: 4 };
  const stepNum = stageMap[b.status] || 1;
  for (let i = 1; i <= 4; i++) {
    const el = document.getElementById('step_' + i);
    if (i < stepNum || (i === 4 && b.status === 'COMPLETED')) {
      el.className = 'w-7 h-7 rounded-full flex items-center justify-center text-xs font-bold border bg-success text-white border-success';
      el.innerText = '✓';
    } else if (i === stepNum) {
      el.className = 'w-7 h-7 rounded-full flex items-center justify-center text-xs font-bold border bg-brand text-white border-brand';
      el.innerText = i;
    } else {
      el.className = 'w-7 h-7 rounded-full flex items-center justify-center text-xs font-bold border bg-white text-muted border-border';
      el.innerText = i;
    }
  }

  const strip = document.getElementById('jobDetailActionStrip');
  if (!isProViewing && b.status === 'PENDING_CONFIRMATION') {
    strip.classList.remove('hidden');
    strip.innerHTML = `
      <div class="flex items-center justify-between gap-3">
        <div>
          <span class="text-xs sm:text-sm font-bold text-dark block">Pro marked job complete</span>
          <span class="text-xs text-muted">${formatUgx(b.serviceAmountUgx)} ready to release from escrow</span>
        </div>
        <button onclick="releaseEscrowFunds()" class="bg-brand hover:bg-brand-dark text-white text-xs font-bold px-4 py-2.5 rounded-xl flex-shrink-0">Release Funds</button>
      </div>
    `;
  } else if (!isProViewing && b.status === 'COMPLETED' && !b.reviewed) {
    strip.classList.remove('hidden');
    strip.innerHTML = `
      <div class="flex items-center justify-between gap-3">
        <span class="text-xs sm:text-sm font-semibold text-success">Completed · Escrow Released</span>
        <button onclick="openReviewModal('${b.id}')" class="border border-brand text-brand hover:bg-violet-50 text-xs font-bold px-4 py-2 rounded-xl">Leave Review</button>
      </div>
    `;
  } else if (isProViewing && b.status !== 'COMPLETED' && b.status !== 'PENDING_CONFIRMATION') {
    const nextLabel = b.status === 'BOOKED' ? 'Mark En Route' : b.status === 'EN_ROUTE' ? 'Start Work' : 'Mark Done & Proof';
    strip.classList.remove('hidden');
    strip.innerHTML = `
      <div class="flex items-center justify-between gap-3">
        <span class="text-xs text-muted">Escrow held: <strong class="text-dark">${formatUgx(b.serviceAmountUgx)}</strong></span>
        <button onclick="advanceProJobStatus('${b.id}')" class="bg-brand hover:bg-brand-dark text-white text-xs font-bold px-4 py-2 rounded-xl">${nextLabel}</button>
      </div>
    `;
  } else {
    strip.classList.add('hidden');
  }

  const chat = document.getElementById('chatMessages');
  chat.innerHTML = b.messages.map(m => {
    if (m.senderId === 'SYSTEM') {
      return `<div class="text-center"><span class="inline-block bg-slate-200/80 text-slate-700 text-[11px] font-medium px-3 py-1 rounded-full">${escapeHtml(m.text)}</span></div>`;
    }
    const isMe = user && m.senderId === user.id;
    return `
      <div class="flex flex-col ${isMe ? 'items-end' : 'items-start'}">
        <div class="max-w-[78%] sm:max-w-md rounded-2xl px-4 py-2.5 text-xs sm:text-sm leading-relaxed ${isMe ? 'bg-brand text-white rounded-tr-xs' : 'bg-white border border-border text-dark rounded-tl-xs'}">
          ${escapeHtml(m.text)}
        </div>
        <span class="text-[10px] text-muted mt-1 px-1">${escapeHtml(m.time)}</span>
      </div>
    `;
  }).join('');
  chat.scrollTop = chat.scrollHeight;
  lucide.createIcons();
}

function sendChatMessage(e) {
  e.preventDefault();
  const input = document.getElementById('chatInput');
  const text = input.value.trim();
  if (!text) return;
  const b = state.bookings.find(x => x.id === activeBookingId);
  const user = getCurrentUser();
  b.messages.push({
    id: 'msg_' + Date.now(),
    senderId: user.id,
    text,
    time: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
  });
  saveState();
  input.value = '';
  renderJobDetail();
}

function openCallModal() {
  const b = state.bookings.find(x => x.id === activeBookingId);
  const user = getCurrentUser();
  const pro = state.pros.find(p => p.id === b.proId);
  const proUser = pro ? state.users.find(u => u.id === pro.userId) : null;
  const num = (user && user.activeMode === 'PRO') ? b.customerPhone : (proUser ? proUser.phone : '+256782998877');
  document.getElementById('callPhoneDisplay').innerText = num;
  document.getElementById('callPhoneLink').href = 'tel:' + num;
  document.getElementById('callProModal').classList.remove('hidden');
}

function releaseEscrowFunds() {
  const b = state.bookings.find(x => x.id === activeBookingId);
  const pro = state.pros.find(p => p.id === b.proId);
  b.status = 'COMPLETED';
  b.escrowStatus = 'RELEASED';
  b.messages.push({
    id: 'msg_rel_' + Date.now(),
    senderId: 'SYSTEM',
    text: `Client released ${formatUgx(b.serviceAmountUgx)} from escrow to ${pro.businessName}.`,
    time: 'Just now'
  });

  pro.escrowBalanceUgx = Math.max(0, (pro.escrowBalanceUgx || 0) - b.serviceAmountUgx);
  pro.availableBalanceUgx = (pro.availableBalanceUgx || 0) + b.serviceAmountUgx;
  state.walletTx.unshift({
    id: 'tx_' + Date.now(),
    proId: pro.id,
    type: 'ESCROW_RELEASE',
    amountUgx: b.serviceAmountUgx,
    title: `Escrow Release · ${b.title}`,
    meta: 'Just now · Fixjob Escrow'
  });

  saveState();
  showToast('Escrow released! Please rate your pro.');
  renderJobDetail();
}

function openReviewModal(bookingId) {
  reviewTargetBookingId = bookingId;
  reviewSelectedStars = 5;
  renderReviewStars();
  document.getElementById('reviewModal').classList.remove('hidden');
}

function renderReviewStars() {
  document.getElementById('reviewStarPicker').innerHTML = [1, 2, 3, 4, 5].map(n => `
    <button type="button" onclick="reviewSelectedStars=${n}; renderReviewStars()" class="text-lg font-bold px-3 py-1.5 rounded-xl border ${n <= reviewSelectedStars ? 'border-amber-400 bg-amber-50 text-amber-600' : 'border-border text-muted'}">★</button>
  `).join('');
}

function submitReview(e) {
  e.preventDefault();
  const b = state.bookings.find(x => x.id === reviewTargetBookingId);
  const pro = state.pros.find(p => p.id === b.proId);
  const user = getCurrentUser();
  const comment = document.getElementById('reviewCommentInput').value.trim();

  pro.reviews.unshift({
    author: user.name,
    neighborhood: user.neighborhood || user.division,
    rating: reviewSelectedStars,
    text: comment
  });
  pro.reviewCount += 1;
  pro.rating = Number((((pro.rating * (pro.reviewCount - 1)) + reviewSelectedStars) / pro.reviewCount).toFixed(1));
  b.reviewed = true;

  saveState();
  document.getElementById('reviewCommentInput').value = '';
  document.getElementById('reviewModal').classList.add('hidden');
  showToast('Review published!');
  renderJobDetail();
}

// PAY-PER-LEAD PRICING & WIN-RATE HELPERS
function timeAgoLabel(ts) {
  const mins = Math.max(1, Math.round((Date.now() - ts) / 60000));
  if (mins < 60) return `${mins}m ago`;
  const hrs = Math.round(mins / 60);
  if (hrs < 24) return `${hrs}h ago`;
  return `${Math.round(hrs / 24)}d ago`;
}

function calculateLeadPricing(job) {
  const baseUgx = LEAD_PRICING.categoryBaseUgx[job.category] || 5000;
  const divisionMult = LEAD_PRICING.divisionMultiplier[job.division] || 1.0;
  const quoteCount = state.quotes.filter(q => q.jobId === job.id).length;
  const maxQuotes = LEAD_PRICING.maxQuotesPerLead;
  const competitionSurchargePct = quoteCount * 15;
  const raw = baseUgx * divisionMult * (1 + competitionSurchargePct / 100);
  const totalUgx = Math.round(raw / 500) * 500;
  const isFull = quoteCount >= maxQuotes;
  const tierLabel = quoteCount === 0
    ? 'Early-bird rate'
    : quoteCount === 1
      ? 'Moderate demand'
      : isFull
        ? 'Lead full'
        : 'High competition';
  return {
    baseUgx,
    divisionMult,
    quoteCount,
    maxQuotes,
    competitionSurchargePct,
    totalUgx,
    isFull,
    tierLabel
  };
}

function getProMetrics(pro) {
  const dynamicSent = state.quotes.filter(q => q.proId === pro.id && !q.id.startsWith('quote_seed_')).length;
  const dynamicWon = state.bookings.filter(b => b.proId === pro.id).length;
  const totalQuotes = (pro.quotesSentBaseline || 0) + dynamicSent;
  const totalWins = (pro.jobsWonBaseline || 0) + dynamicWon;
  const winRatePct = totalQuotes > 0 ? Math.min(98, Math.round((totalWins / totalQuotes) * 100)) : 0;
  return {
    avgResponseMins: pro.avgResponseMins || 15,
    winRatePct,
    totalQuotes,
    totalWins
  };
}

function renderProSubscriptionBanner() {
  const pro = getCurrentProProfile();
  const banner = document.getElementById('proSubscriptionBanner');
  if (!pro || !banner) return;

  const status = pro.subscriptionStatus || 'ACTIVE';
  let badgeHtml = '';
  let cardBg = 'bg-white border-border';
  let actionButtons = '';

  if (status === 'ACTIVE') {
    badgeHtml = `<span class="bg-emerald-50 text-success border border-emerald-200 px-2.5 py-0.5 rounded-full text-[10px] font-bold inline-flex items-center gap-1"><span class="w-1.5 h-1.5 rounded-full bg-success"></span><span>Active (UGX 20k/mo)</span></span>`;
    cardBg = 'bg-white border-emerald-200';
    actionButtons = `
      <div class="flex items-center gap-2 pt-1">
        <button onclick="payProSubscription()" class="bg-success hover:bg-emerald-700 text-white text-[11px] font-semibold px-3 py-2 rounded-xl flex-1">Pay Next Month (20k)</button>
        <button onclick="simulateSubscriptionReminder()" class="bg-slate-100 hover:bg-slate-200 text-slate-700 text-[11px] font-medium px-3 py-2 rounded-xl">Test Reminder</button>
      </div>
    `;
  } else if (status === 'GRACE_PERIOD') {
    badgeHtml = `<span class="bg-amber-50 text-amber-700 border border-amber-200 px-2.5 py-0.5 rounded-full text-[10px] font-bold inline-flex items-center gap-1"><span class="w-1.5 h-1.5 rounded-full bg-amber-500"></span><span>Grace · ${pro.graceDaysLeft} Days Left</span></span>`;
    cardBg = 'bg-amber-50/50 border-amber-300';
    actionButtons = `
      <p class="text-[11px] text-amber-800 font-medium">Reminder sent: Monthly subscription (UGX 20,000 / 20shl) delayed. Pay within 3 days or your account will be frozen.</p>
      <div class="flex items-center gap-2 pt-1">
        <button onclick="payProSubscription()" class="bg-brand hover:bg-brand-dark text-white text-[11px] font-semibold px-3 py-2 rounded-xl flex-1">Pay UGX 20,000 Now</button>
        <button onclick="simulateSubscriptionFreeze()" class="bg-red-100 hover:bg-red-200 text-red-700 text-[11px] font-medium px-3 py-2 rounded-xl">Test Freeze</button>
      </div>
    `;
  } else if (status === 'FROZEN') {
    badgeHtml = `<span class="bg-red-50 text-red-700 border border-red-200 px-2.5 py-0.5 rounded-full text-[10px] font-bold inline-flex items-center gap-1"><span class="w-1.5 h-1.5 rounded-full bg-red-600"></span><span>Frozen (Unpaid)</span></span>`;
    cardBg = 'bg-red-50/70 border-red-300';
    actionButtons = `
      <p class="text-[11px] text-red-800 font-medium">Account frozen because monthly subscription (UGX 20,000) was not paid after 3-day grace period.</p>
      <div class="pt-1">
        <button onclick="payProSubscription()" class="w-full bg-brand hover:bg-brand-dark text-white font-bold py-2.5 rounded-xl text-xs">Pay UGX 20,000 to Unfreeze</button>
      </div>
    `;
  } else {
    badgeHtml = `<span class="bg-slate-100 text-slate-700 border border-slate-300 px-2.5 py-0.5 rounded-full text-[10px] font-bold">Disqualified</span>`;
    cardBg = 'bg-slate-50 border-slate-300';
    actionButtons = `
      <p class="text-[11px] text-muted font-medium">Your pro account is disqualified / no longer active.</p>
      <button onclick="payProSubscription()" class="mt-2 w-full bg-brand text-white text-xs font-bold py-2 rounded-xl">Reactivate Pro Account</button>
    `;
  }

  banner.innerHTML = `
    <div class="border ${cardBg} rounded-2xl p-4 space-y-2.5 shadow-xs">
      <div class="flex items-center justify-between gap-2 flex-wrap">
        <span class="text-xs font-bold text-dark">Pro Subscription</span>
        ${badgeHtml}
      </div>
      <p class="text-[11px] text-muted">Mandatory booking &amp; lead access subscription. Due: ${escapeHtml(pro.subscriptionDueDate || '2026-04-15')}</p>
      ${actionButtons}
      <div class="flex items-center justify-between pt-2 border-t border-slate-100/80 text-[10px] text-muted">
        <span>Support: +256 800 100</span>
        <button onclick="disqualifyProAccount()" class="text-red-600 font-medium hover:underline">Stop Service / Disqualify</button>
      </div>
    </div>
  `;
}

function payProSubscription() {
  const pro = getCurrentProProfile();
  if (!pro) return;
  pro.subscriptionStatus = 'ACTIVE';
  pro.graceDaysLeft = 3;
  pro.reminderSent = false;
  pro.subscriptionDueDate = '2026-05-15';
  saveState();
  showToast('Monthly subscription of UGX 20,000 paid successfully via Mobile Money!');
  renderProLeads();
}

function simulateSubscriptionReminder() {
  const pro = getCurrentProProfile();
  if (!pro) return;
  pro.subscriptionStatus = 'GRACE_PERIOD';
  pro.graceDaysLeft = 3;
  pro.reminderSent = true;
  saveState();
  showToast('Reminder sent: 3-day grace period started for UGX 20,000 subscription.', 'error');
  renderProLeads();
}

function simulateSubscriptionFreeze() {
  const pro = getCurrentProProfile();
  if (!pro) return;
  pro.subscriptionStatus = 'FROZEN';
  saveState();
  showToast('Subscription unpaid after 3 days. Pro account is now FROZEN.', 'error');
  renderProLeads();
}

function disqualifyProAccount() {
  const pro = getCurrentProProfile();
  if (!pro) return;
  pro.subscriptionStatus = 'DISQUALIFIED';
  saveState();
  showToast('Pro account disqualified and removed from marketplace.', 'error');
  renderProLeads();
}

function scoreQuoteForWinRank(quote) {
  const pro = state.pros.find(p => p.id === quote.proId);
  const ratingScore = (pro ? pro.rating : 4.5) * 20;
  const reviewTrust = Math.min(pro ? pro.reviewCount : 0, 150) * 0.1;
  const respMins = quote.responseMinutes || (pro ? pro.avgResponseMins : 30);
  const speedBonus = Math.max(0, 60 - respMins) * 0.5;
  return ratingScore + reviewTrust + speedBonus;
}

// PRO MODE: LEADS, QUOTES, JOBS, WALLET
function toggleProAvailability() {
  const pro = getCurrentProProfile();
  if (!pro) return;
  pro.isAvailable = !pro.isAvailable;
  saveState();
  renderProLeads();
  showToast(pro.isAvailable ? 'You are now Available for leads.' : 'Marked Unavailable.');
}

function setProLeadsTab(tab) {
  activeProLeadsTab = tab;
  document.getElementById('tabProLeadsNew').className = tab === 'new' ? 'pro-leads-tab pb-3 border-b-2 border-brand text-brand' : 'pro-leads-tab pb-3 border-b-2 border-transparent text-muted hover:text-dark';
  document.getElementById('tabProLeadsSent').className = tab === 'sent' ? 'pro-leads-tab pb-3 border-b-2 border-brand text-brand' : 'pro-leads-tab pb-3 border-b-2 border-transparent text-muted hover:text-dark';
  renderProLeads();
}

function renderProLeads() {
  const pro = getCurrentProProfile();
  if (!pro) return;
  document.getElementById('proLeadsSubtitle').innerText = `${pro.category} · ${pro.baseLocation}`;
  document.getElementById('proLeadsWalletPill').innerText = formatUgx(pro.availableBalanceUgx);
  document.getElementById('proAvailDot').className = 'w-2 h-2 rounded-full ' + (pro.isAvailable ? 'bg-success' : 'bg-slate-400');
  document.getElementById('proAvailText').innerText = pro.isAvailable ? 'Available' : 'Paused';

  renderProSubscriptionBanner();

  const metrics = getProMetrics(pro);
  document.getElementById('proPerformanceBanner').innerHTML = `
    <div class="bg-white border border-border rounded-2xl p-4 space-y-2.5">
      <h3 class="text-xs font-bold text-dark">Your Performance</h3>
      <div class="grid grid-cols-3 text-center divide-x divide-slate-100">
        <div>
          <span class="text-sm font-extrabold text-dark block">★ ${pro.rating.toFixed(1)}</span>
          <span class="text-[10px] text-muted">${pro.reviewCount} Reviews</span>
        </div>
        <div>
          <span class="text-sm font-extrabold text-dark block">${metrics.avgResponseMins}m</span>
          <span class="text-[10px] text-muted">Avg Response</span>
        </div>
        <div>
          <span class="text-sm font-extrabold text-success block">${metrics.winRatePct}%</span>
          <span class="text-[10px] text-muted">Win Rate</span>
        </div>
      </div>
      <p class="text-[11px] text-muted pt-2 border-t border-slate-100 leading-relaxed">
        Pay-per-lead pricing varies by trade, Kampala division &amp; competition. Faster responses rank your quote first.
      </p>
    </div>
  `;

  const list = document.getElementById('proLeadsList');
  if (activeProLeadsTab === 'new') {
    const myQuotedJobIds = state.quotes.filter(q => q.proId === pro.id).map(q => q.jobId);
    const leads = state.jobs.filter(j =>
      j.status === 'OPEN' &&
      j.category === pro.category &&
      (!j.targetProId || j.targetProId === pro.id) &&
      !myQuotedJobIds.includes(j.id)
    );
    if (!leads.length) {
      list.innerHTML = `<div class="bg-white border border-border rounded-2xl p-10 text-center"><p class="text-sm font-bold text-dark">No new ${escapeHtml(pro.category)} leads right now</p><p class="text-xs text-muted mt-1">Post a job in Customer Mode to see it appear here live.</p></div>`;
      return;
    }
    list.innerHTML = leads.map(j => {
      const pricing = calculateLeadPricing(j);
      const isUnlocked = (pro.unlockedJobIds || []).includes(j.id);
      const compBadgeClass = pricing.isFull
        ? 'bg-slate-100 text-muted'
        : pricing.quoteCount === 0
          ? 'bg-emerald-50 text-success'
          : 'bg-amber-50 text-amber-700';
      let ctaButton = '';
      if (pricing.isFull && !isUnlocked) {
        ctaButton = `<button disabled class="bg-slate-100 text-muted text-xs font-semibold px-3.5 py-2 rounded-xl cursor-not-allowed">Lead Full (${pricing.maxQuotes}/${pricing.maxQuotes})</button>`;
      } else if (isUnlocked) {
        ctaButton = `<button onclick="openSendQuoteModal('${j.id}')" class="bg-success hover:bg-emerald-700 text-white text-xs font-bold px-4 py-2 rounded-xl">Send Quote (Unlocked)</button>`;
      } else {
        ctaButton = `<button onclick="openUnlockLeadModal('${j.id}')" class="bg-brand hover:bg-brand-dark text-white text-xs font-bold px-4 py-2 rounded-xl">Unlock · ${formatUgx(pricing.totalUgx)}</button>`;
      }

      return `
        <div class="bg-white border border-border rounded-2xl p-5 space-y-3">
          <div class="flex items-start justify-between gap-3">
            <h3 class="text-sm font-bold text-dark">${escapeHtml(j.title)}</h3>
            <span class="text-xs text-muted flex-shrink-0">${timeAgoLabel(j.createdAt)} · ${j.timing === 'TODAY' ? 'Today' : j.timing === 'THIS_WEEK' ? 'This week' : 'Flexible'}</span>
          </div>
          <div class="flex items-center justify-between gap-2 flex-wrap">
            <span class="text-xs text-muted">${escapeHtml(j.neighborhood)}, ${escapeHtml(j.division)}${j.budgetUgx ? ' · Budget ' + formatUgx(j.budgetUgx) : ''}</span>
            <span class="text-[11px] font-semibold px-2.5 py-0.5 rounded-full ${compBadgeClass}">${pricing.quoteCount}/${pricing.maxQuotes} pros · ${pricing.tierLabel}</span>
          </div>
          <div class="flex items-start gap-3">
            <p class="text-xs sm:text-sm text-slate-700 leading-relaxed flex-1">${escapeHtml(j.description)}</p>
            ${j.photo ? `<img src="${j.photo}" class="w-16 h-16 rounded-xl object-cover border border-border flex-shrink-0" />` : ''}
          </div>
          <div class="pt-3 border-t border-slate-100 flex items-center justify-between gap-3">
            <div class="min-w-0">
              <span class="text-xs font-bold text-dark block">${isUnlocked ? 'Unlocked · Ready to quote' : 'Lead fee: ' + formatUgx(pricing.totalUgx)}</span>
              <span class="text-[11px] text-muted block truncate">${escapeHtml(j.division)} (${pricing.divisionMult}x) · +${pricing.competitionSurchargePct}% comp</span>
            </div>
            ${ctaButton}
          </div>
        </div>
      `;
    }).join('');
  } else {
    const sent = state.quotes.filter(q => q.proId === pro.id);
    if (!sent.length) {
      list.innerHTML = `<div class="bg-white border border-border rounded-2xl p-10 text-center"><p class="text-sm font-bold text-dark">No sent quotes yet</p></div>`;
      return;
    }
    list.innerHTML = sent.map(q => {
      const job = state.jobs.find(j => j.id === q.jobId);
      return `
        <div class="bg-white border border-border rounded-2xl p-5 space-y-2">
          <div class="flex justify-between items-start gap-3">
            <h3 class="text-sm font-bold text-dark">${escapeHtml(job ? job.title : 'Job')}</h3>
            <span class="text-sm font-extrabold text-dark">${formatUgx(q.amountUgx)}</span>
          </div>
          <p class="text-xs text-muted">${escapeHtml(q.arrivalEta)} · ${escapeHtml(q.warranty)} · Status: <strong class="text-dark">${q.status}</strong></p>
          <p class="text-xs text-muted">Lead fee paid: ${formatUgx(q.leadCostUgx || 0)} · Response: ${q.responseMinutes || pro.avgResponseMins}m</p>
          <p class="text-xs sm:text-sm text-slate-600 pt-1">${escapeHtml(q.note)}</p>
        </div>
      `;
    }).join('');
  }
  lucide.createIcons();
}

function openUnlockLeadModal(jobId) {
  unlockTargetJobId = jobId;
  const job = state.jobs.find(j => j.id === jobId);
  const pro = getCurrentProProfile();
  if (!job || !pro) return;

  if (pro.subscriptionStatus === 'FROZEN' || pro.subscriptionStatus === 'DISQUALIFIED') {
    showToast('Subscription required: Your account is frozen/disqualified. Pay UGX 20,000 monthly subscription to unlock leads.', 'error');
    return;
  }

  const pricing = calculateLeadPricing(job);
  const balance = pro.availableBalanceUgx || 0;
  const canAfford = balance >= pricing.totalUgx;

  document.getElementById('unlockLeadTitle').innerText = job.title;
  document.getElementById('unlockLeadMeta').innerText = `${job.neighborhood}, ${job.division} · ${pricing.quoteCount}/${pricing.maxQuotes} pros competing`;
  document.getElementById('unlockBreakCat').innerText = job.category;
  document.getElementById('unlockBreakBase').innerText = formatUgx(pricing.baseUgx);
  document.getElementById('unlockBreakDiv').innerText = job.division;
  document.getElementById('unlockBreakLoc').innerText = `${pricing.divisionMult}x`;
  document.getElementById('unlockBreakQuotes').innerText = `${pricing.quoteCount}/${pricing.maxQuotes}`;
  document.getElementById('unlockBreakComp').innerText = `+${pricing.competitionSurchargePct}%`;
  document.getElementById('unlockLeadFee').innerText = formatUgx(pricing.totalUgx);
  document.getElementById('unlockWalletBalance').innerText = formatUgx(balance);

  const actionsEl = document.getElementById('unlockLeadActions');
  if (canAfford) {
    actionsEl.innerHTML = `
      <button type="button" onclick="confirmUnlockLead()" class="w-full bg-brand hover:bg-brand-dark text-white font-bold py-3 rounded-xl text-xs">
        Pay ${formatUgx(pricing.totalUgx)} &amp; Unlock Lead
      </button>
    `;
  } else {
    actionsEl.innerHTML = `
      <p class="text-xs text-red-600 font-medium text-center">Insufficient wallet balance. Top up via Mobile Money to unlock this lead.</p>
      <button type="button" onclick="closeUnlockLeadModal(false); openTopUpModal();" class="w-full bg-brand hover:bg-brand-dark text-white font-bold py-3 rounded-xl text-xs">
        Top Up MoMo Wallet
      </button>
    `;
  }
  document.getElementById('unlockLeadModal').classList.remove('hidden');
  lucide.createIcons();
}

function closeUnlockLeadModal(clearTarget = true) {
  if (clearTarget) unlockTargetJobId = null;
  document.getElementById('unlockLeadModal').classList.add('hidden');
}

function confirmUnlockLead() {
  const job = state.jobs.find(j => j.id === unlockTargetJobId);
  const pro = getCurrentProProfile();
  if (!job || !pro) return;

  const pricing = calculateLeadPricing(job);
  if ((pro.availableBalanceUgx || 0) < pricing.totalUgx) {
    showToast('Insufficient balance. Please top up your MoMo wallet.', 'error');
    return;
  }

  pro.availableBalanceUgx -= pricing.totalUgx;
  pro.unlockedJobIds = pro.unlockedJobIds || [];
  if (!pro.unlockedJobIds.includes(job.id)) {
    pro.unlockedJobIds.push(job.id);
  }
  state.walletTx.unshift({
    id: 'tx_lead_' + Date.now(),
    proId: pro.id,
    type: 'LEAD_FEE',
    amountUgx: pricing.totalUgx,
    title: `Lead Unlock · ${job.title}`,
    meta: `Just now · ${job.division} (${pricing.divisionMult}x, ${pricing.quoteCount}/${pricing.maxQuotes} comp)`
  });
  saveState();
  const unlockedId = job.id;
  closeUnlockLeadModal();
  showToast(`Lead unlocked for ${formatUgx(pricing.totalUgx)}. Send your quote now!`);
  renderProLeads();
  openSendQuoteModal(unlockedId);
}

function openSendQuoteModal(jobId) {
  const pro = getCurrentProProfile();
  if (pro && !(pro.unlockedJobIds || []).includes(jobId)) {
    openUnlockLeadModal(jobId);
    return;
  }
  quoteTargetJobId = jobId;
  const job = state.jobs.find(j => j.id === jobId);
  document.getElementById('quoteModalJobTitle').innerText = job.title;
  document.getElementById('quoteModalJobMeta').innerText = `${job.neighborhood} · Client budget: ${job.budgetUgx ? formatUgx(job.budgetUgx) : 'Open'}`;
  document.getElementById('quoteAmountInput').value = job.budgetUgx || 100000;
  document.getElementById('quoteNoteInput').value = '';
  document.getElementById('sendQuoteModal').classList.remove('hidden');
  lucide.createIcons();
}

function closeSendQuoteModal() {
  document.getElementById('sendQuoteModal').classList.add('hidden');
}

function submitProQuote(e) {
  e.preventDefault();
  const pro = getCurrentProProfile();
  const job = state.jobs.find(j => j.id === quoteTargetJobId);
  const amount = Number(document.getElementById('quoteAmountInput').value);
  const eta = document.getElementById('quoteEtaInput').value;
  const warranty = document.getElementById('quoteWarrantyInput').value;
  const note = document.getElementById('quoteNoteInput').value.trim();

  const responseMinutes = job
    ? Math.max(1, Math.round((Date.now() - job.createdAt) / 60000))
    : (pro.avgResponseMins || 15);
  const pricing = job ? calculateLeadPricing(job) : { totalUgx: 6000 };

  state.quotes.unshift({
    id: 'quote_' + Date.now(),
    jobId: quoteTargetJobId,
    proId: pro.id,
    amountUgx: amount,
    arrivalEta: eta,
    warranty,
    note,
    leadCostUgx: pricing.totalUgx,
    responseMinutes,
    status: 'PENDING',
    createdAt: Date.now()
  });

  if (pro.avgResponseMins) {
    pro.avgResponseMins = Math.max(1, Math.round((pro.avgResponseMins + Math.min(responseMinutes, 60)) / 2));
  }
  saveState();
  closeSendQuoteModal();
  showToast('Quote sent! Fast response boosts your win rank.');
  renderProLeads();
}

function setProJobsTab(tab) {
  activeProJobsTab = tab;
  document.getElementById('tabProJobsActive').className = tab === 'active' ? 'pro-jobs-tab pb-3 border-b-2 border-brand text-brand' : 'pro-jobs-tab pb-3 border-b-2 border-transparent text-muted hover:text-dark';
  document.getElementById('tabProJobsCompleted').className = tab === 'completed' ? 'pro-jobs-tab pb-3 border-b-2 border-brand text-brand' : 'pro-jobs-tab pb-3 border-b-2 border-transparent text-muted hover:text-dark';
  renderProJobsScreen();
}

function renderProJobsScreen() {
  const pro = getCurrentProProfile();
  if (!pro) return;
  document.getElementById('proJobsWalletLink').innerText = 'Wallet: ' + formatUgx(pro.availableBalanceUgx);
  const list = document.getElementById('proJobsList');

  const jobs = state.bookings.filter(b =>
    b.proId === pro.id && (activeProJobsTab === 'active' ? b.status !== 'COMPLETED' : b.status === 'COMPLETED')
  );

  if (!jobs.length) {
    list.innerHTML = `<div class="sm:col-span-2 bg-white border border-border rounded-2xl p-10 text-center"><p class="text-sm font-bold text-dark">No ${activeProJobsTab} jobs</p><p class="text-xs text-muted mt-1">Booked jobs funded via MoMo Escrow appear here.</p></div>`;
    return;
  }

  list.innerHTML = jobs.map(b => {
    let actionBtn = '';
    if (b.status === 'BOOKED') actionBtn = `<button onclick="advanceProJobStatus('${b.id}')" class="border border-brand text-brand hover:bg-violet-50 text-xs font-bold px-3.5 py-2 rounded-xl">Mark En Route</button>`;
    else if (b.status === 'EN_ROUTE') actionBtn = `<button onclick="advanceProJobStatus('${b.id}')" class="bg-brand hover:bg-brand-dark text-white text-xs font-bold px-3.5 py-2 rounded-xl">Start Work</button>`;
    else if (b.status === 'IN_PROGRESS') actionBtn = `<button onclick="advanceProJobStatus('${b.id}')" class="bg-brand hover:bg-brand-dark text-white text-xs font-bold px-3.5 py-2 rounded-xl">Mark Done &amp; Proof</button>`;
    else if (b.status === 'PENDING_CONFIRMATION') actionBtn = `<span class="text-xs font-medium text-muted">Awaiting client sign-off</span>`;
    else actionBtn = `<span class="text-xs font-bold text-success">Paid out</span>`;

    return `
      <div class="bg-white border border-border rounded-2xl p-5 space-y-3">
        <div class="flex justify-between items-start gap-3">
          <div>
            <h3 class="text-sm font-bold text-dark">${escapeHtml(b.title)}</h3>
            <p class="text-xs text-muted mt-0.5">${escapeHtml(b.customerName)} · ${escapeHtml(b.address)}</p>
            ${b.landmarkNote ? `<p class="text-xs text-muted">Note: ${escapeHtml(b.landmarkNote)}</p>` : ''}
          </div>
          <span class="text-sm font-extrabold text-dark flex-shrink-0">${formatUgx(b.serviceAmountUgx)}</span>
        </div>
        <div class="pt-3 border-t border-slate-100 flex items-center justify-between">
          <button onclick="openJobDetail('${b.id}')" class="border border-border hover:bg-slate-50 text-dark text-xs font-semibold px-3.5 py-2 rounded-xl">Chat</button>
          ${actionBtn}
        </div>
      </div>
    `;
  }).join('');
  lucide.createIcons();
}

function advanceProJobStatus(bookingId) {
  const b = state.bookings.find(x => x.id === bookingId);
  if (!b) return;
  if (b.status === 'BOOKED') {
    b.status = 'EN_ROUTE';
    b.messages.push({ id: 'm_' + Date.now(), senderId: 'SYSTEM', text: 'Pro is on the way to your location.', time: 'Just now' });
    saveState();
    showToast('Status updated: En route');
  } else if (b.status === 'EN_ROUTE') {
    b.status = 'IN_PROGRESS';
    b.messages.push({ id: 'm_' + Date.now(), senderId: 'SYSTEM', text: 'Pro has started work.', time: 'Just now' });
    saveState();
    showToast('Status updated: Working');
  } else if (b.status === 'IN_PROGRESS') {
    completeTargetBookingId = bookingId;
    document.getElementById('proofNoteInput').value = '';
    document.getElementById('completeProofModal').classList.remove('hidden');
    return;
  }
  if (currentScreen === 'jobDetail') renderJobDetail();
  else renderProJobsScreen();
}

function submitCompleteProof(e) {
  e.preventDefault();
  const b = state.bookings.find(x => x.id === completeTargetBookingId);
  const pro = getCurrentProProfile();
  const note = document.getElementById('proofNoteInput').value.trim();
  b.status = 'PENDING_CONFIRMATION';
  b.messages.push({ id: 'm_done_' + Date.now(), senderId: 'SYSTEM', text: 'Pro marked this job completed.', time: 'Just now' });
  b.messages.push({ id: 'm_note_' + Date.now(), senderId: pro.userId, text: 'Completion proof: ' + note, time: 'Just now' });
  saveState();
  document.getElementById('completeProofModal').classList.add('hidden');
  showToast('Completion proof sent to customer!');
  if (currentScreen === 'jobDetail') renderJobDetail();
  else renderProJobsScreen();
}

// PRO WALLET
function renderProWalletScreen() {
  const pro = getCurrentProProfile();
  if (!pro) return;
  document.getElementById('walletAvailable').innerText = formatUgx(pro.availableBalanceUgx);
  document.getElementById('walletEscrow').innerText = 'Pending in escrow: ' + formatUgx(pro.escrowBalanceUgx);

  const txs = state.walletTx.filter(t => t.proId === pro.id);
  document.getElementById('walletTxList').innerHTML = txs.length ? txs.map(t => {
    const isCredit = t.type === 'ESCROW_RELEASE' || t.type === 'TOP_UP';
    return `
      <div class="py-3 flex justify-between items-start gap-3">
        <div>
          <span class="font-semibold text-dark block text-xs sm:text-sm">${escapeHtml(t.title)}</span>
          <span class="text-xs text-muted">${escapeHtml(t.meta)}</span>
        </div>
        <span class="font-bold text-xs sm:text-sm flex-shrink-0 ${isCredit ? 'text-success' : 'text-dark'}">
          ${isCredit ? '+' : '-'}${formatUgx(t.amountUgx)}
        </span>
      </div>
    `;
  }).join('') : '<p class="text-xs text-muted py-3">No transactions yet.</p>';
}

function openTopUpModal() {
  const user = getCurrentUser();
  document.getElementById('topUpPhoneInput').value = (user && (user.momoNumber || user.phone)) || '+256782998877';
  document.getElementById('topUpModal').classList.remove('hidden');
  lucide.createIcons();
}

function closeTopUpModal() {
  document.getElementById('topUpModal').classList.add('hidden');
}

function submitTopUp(e) {
  e.preventDefault();
  const pro = getCurrentProProfile();
  if (!pro) return;
  const amount = Number(document.getElementById('topUpAmountInput').value);
  const phone = normalizePhone(document.getElementById('topUpPhoneInput').value);
  if (amount < 5000) {
    showToast('Minimum MoMo top-up is UGX 5,000.', 'error');
    return;
  }
  pro.availableBalanceUgx = (pro.availableBalanceUgx || 0) + amount;
  state.walletTx.unshift({
    id: 'tx_topup_' + Date.now(),
    proId: pro.id,
    type: 'TOP_UP',
    amountUgx: amount,
    title: `Lead Credits Top Up (${phone})`,
    meta: 'Just now · MoMo Deposit'
  });
  saveState();
  closeTopUpModal();
  showToast(`${formatUgx(amount)} added to your wallet!`);
  if (currentScreen === 'proWallet') renderProWalletScreen();
  if (currentScreen === 'proLeads') renderProLeads();
  if (unlockTargetJobId) {
    openUnlockLeadModal(unlockTargetJobId);
  }
}

function openWithdrawModal() {
  const pro = getCurrentProProfile();
  const user = getCurrentUser();
  if (!pro || pro.availableBalanceUgx < 5000) {
    showToast('Minimum withdrawal balance is UGX 5,000.', 'error');
    return;
  }
  document.getElementById('withdrawAmountInput').value = pro.availableBalanceUgx;
  document.getElementById('withdrawAmountInput').max = pro.availableBalanceUgx;
  document.getElementById('withdrawMaxHint').innerText = 'Max available: ' + formatUgx(pro.availableBalanceUgx);
  document.getElementById('withdrawPhoneInput').value = user.momoNumber || user.phone;
  document.getElementById('withdrawModal').classList.remove('hidden');
}

function closeWithdrawModal() {
  document.getElementById('withdrawModal').classList.add('hidden');
}

function submitWithdrawal(e) {
  e.preventDefault();
  const pro = getCurrentProProfile();
  const amount = Number(document.getElementById('withdrawAmountInput').value);
  const phone = normalizePhone(document.getElementById('withdrawPhoneInput').value);
  if (amount <= 0 || amount > pro.availableBalanceUgx) {
    showToast('Invalid withdrawal amount.', 'error');
    return;
  }
  pro.availableBalanceUgx -= amount;
  state.walletTx.unshift({
    id: 'tx_' + Date.now(),
    proId: pro.id,
    type: 'WITHDRAWAL',
    amountUgx: amount,
    title: `Withdrawal to MoMo (${phone})`,
    meta: 'Just now · Completed'
  });
  saveState();
  closeWithdrawModal();
  showToast(`${formatUgx(amount)} sent to ${phone}.`);
  renderProWalletScreen();
}

// ACCOUNT SCREEN
function renderAccountScreen() {
  const user = getCurrentUser();
  const pro = getCurrentProProfile();
  const container = document.getElementById('accountContent');

  if (!user) {
    container.innerHTML = `
      <div class="bg-white border border-border rounded-2xl p-8 text-center space-y-4">
        <h2 class="text-base font-bold text-dark">Sign in to Fixjob</h2>
        <p class="text-xs sm:text-sm text-muted max-w-sm mx-auto">Manage bookings, request quotes, or join Kampala's verified pros.</p>
        <div class="flex justify-center gap-3 pt-1">
          <button onclick="openAuthModal('signin')" class="border border-border px-6 py-2.5 rounded-xl text-xs font-semibold text-dark hover:bg-slate-50">Sign In</button>
          <button onclick="openAuthModal('signup')" class="bg-brand hover:bg-brand-dark text-white px-6 py-2.5 rounded-xl text-xs font-bold">Sign Up</button>
        </div>
      </div>
    `;
    return;
  }

  const initials = user.name.split(' ').map(w => w[0]).join('').slice(0, 2).toUpperCase();
  container.innerHTML = `
    <div class="bg-white border border-border rounded-2xl p-5 flex items-center justify-between">
      <div class="flex items-center gap-3.5">
        <div class="w-12 h-12 rounded-full bg-violet-50 border border-violet-200 flex items-center justify-center text-sm font-bold text-brand">${escapeHtml(initials)}</div>
        <div>
          <h2 class="text-sm sm:text-base font-bold text-dark">${escapeHtml(user.name)}</h2>
          <span class="text-xs text-muted">${escapeHtml(user.phone)}</span>
        </div>
      </div>
      <span class="text-xs font-bold text-success bg-emerald-50 border border-emerald-200 px-3 py-1 rounded-full">✓ Verified</span>
    </div>

    ${pro ? `
      <div class="bg-white border border-border rounded-2xl p-5 flex items-center justify-between gap-4">
        <div>
          <h3 class="text-sm font-bold text-dark">${user.activeMode === 'PRO' ? 'Switch to Customer Mode' : 'Switch to Pro Mode'}</h3>
          <p class="text-xs text-muted mt-0.5">${user.activeMode === 'PRO' ? 'Browse pros and post your own jobs' : 'Manage leads, jobs & MoMo payouts'}</p>
        </div>
        <button onclick="toggleUserMode()" class="bg-brand hover:bg-brand-dark text-white text-xs font-bold px-4 py-2.5 rounded-xl flex-shrink-0">Switch Mode</button>
      </div>
    ` : `
      <div class="bg-white border border-border rounded-2xl p-5 flex items-center justify-between gap-4">
        <div>
          <h3 class="text-sm font-bold text-dark">Are you a Kampala fundi?</h3>
          <p class="text-xs text-muted mt-0.5">Sign up a Pro account to receive job leads.</p>
        </div>
        <button onclick="signOut(); openAuthModal('signup'); setSignupRole('PRO');" class="border border-brand text-brand hover:bg-violet-50 text-xs font-bold px-4 py-2 rounded-xl flex-shrink-0">Join as Pro</button>
      </div>
    `}

    <div class="bg-white border border-border rounded-2xl divide-y divide-slate-100 text-xs sm:text-sm">
      <div class="p-4 flex justify-between">
        <span class="text-muted">Saved Address</span>
        <span class="font-semibold text-dark">${escapeHtml(user.neighborhood)}, ${escapeHtml(user.division)}</span>
      </div>
      <div class="p-4 flex justify-between">
        <span class="text-muted">Mobile Money</span>
        <span class="font-semibold text-dark">${escapeHtml(user.momoProvider)} · ${escapeHtml(user.momoNumber)}</span>
      </div>
      <div class="p-4 flex justify-between">
        <span class="text-muted">ID &amp; Trade Verification</span>
        <span class="font-bold text-success">${pro ? escapeHtml(pro.tradeLicenseLabel) : 'National ID Verified'}</span>
      </div>
    </div>

    <button onclick="signOut()" class="w-full bg-white border border-border text-red-600 font-bold py-3.5 rounded-2xl text-xs sm:text-sm hover:bg-red-50 transition-colors">
      Sign Out
    </button>

    <div class="text-center pt-1">
      <button onclick="resetDemoData()" class="text-xs text-muted hover:text-dark underline">Reset demo data</button>
      <span class="text-xs text-muted block mt-1">fixjob.app · Kampala</span>
    </div>
  `;
}

function toggleUserMode() {
  const user = getCurrentUser();
  if (!user) return;
  user.activeMode = user.activeMode === 'PRO' ? 'CUSTOMER' : 'PRO';
  saveState();
  showToast('Switched to ' + (user.activeMode === 'PRO' ? 'Pro Mode' : 'Customer Mode'));
  switchScreen(user.activeMode === 'PRO' ? 'proLeads' : 'explore');
}

function syncVisualViewport() {
  const vv = window.visualViewport;
  const root = document.documentElement;
  if (vv) {
    root.style.setProperty('--vvh', `${Math.round(vv.height)}px`);
    root.style.setProperty('--vvt', `${Math.round(vv.offsetTop)}px`);
  } else {
    root.style.setProperty('--vvh', `${window.innerHeight}px`);
    root.style.setProperty('--vvt', '0px');
  }
}

function setupViewportKeyboardGuard() {
  syncVisualViewport();
  if (window.visualViewport) {
    window.visualViewport.addEventListener('resize', syncVisualViewport);
    window.visualViewport.addEventListener('scroll', syncVisualViewport);
  }
  window.addEventListener('resize', syncVisualViewport);
  document.addEventListener('focusin', (e) => {
    const el = e.target;
    if (!el || !el.closest || !el.closest('.modal-card')) return;
    setTimeout(() => {
      syncVisualViewport();
      if (typeof el.scrollIntoView === 'function') {
        el.scrollIntoView({ block: 'center', behavior: 'smooth' });
      }
    }, 180);
  });
}

// INIT
window.addEventListener('DOMContentLoaded', () => {
  setupViewportKeyboardGuard();
  switchScreen('explore');

  document.addEventListener('click', (e) => {
    const dd = document.getElementById('divisionDropdown');
    if (dd && !dd.classList.contains('hidden')) {
      if (!e.target.closest('#divisionDropdown') && !e.target.closest('button[onclick="toggleDivisionMenu()"]')) {
        dd.classList.add('hidden');
      }
    }
  });

  document.addEventListener('keydown', (e) => {
    if (e.key === 'Escape') {
      ['authModal', 'sendQuoteModal', 'momoPinModal', 'callProModal', 'completeProofModal', 'withdrawModal', 'reviewModal', 'unlockLeadModal', 'topUpModal']
        .forEach(id => document.getElementById(id)?.classList.add('hidden'));
      document.getElementById('divisionDropdown')?.classList.add('hidden');
    }
  });
});
