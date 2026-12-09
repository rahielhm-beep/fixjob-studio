const STORAGE_KEY = 'fixjob_ug_v2';

const LEAD_PRICING = {
  maxQuotesPerLead: 4,
  categoryBaseUgx: {
    Plumbing: 6000,
    Electrical: 7000,
    Cleaning: 4500,
    Compound: 4000,
    Painting: 6000,
    Movers: 6500
  },
  divisionMultiplier: {
    Central: 1.35,
    Nakawa: 1.25,
    Makindye: 1.15,
    Rubaga: 1.0,
    Kawempe: 1.0
  }
};

function getSeedData() {
  return {
    currentUserId: null, // Logged out initially so Sign In / Sign Up buttons shine
    users: [
      {
        id: 'user_cust_1',
        name: 'Brian Kigozi',
        phone: '+256772123456',
        password: 'password123',
        role: 'CUSTOMER',
        activeMode: 'CUSTOMER',
        division: 'Nakawa',
        neighborhood: 'Ntinda, Ministers Village',
        momoProvider: 'MTN',
        momoNumber: '+256772123456',
        isVerified: true
      },
      {
        id: 'user_pro_1',
        name: 'Joseph Mukasa',
        phone: '+256782998877',
        password: 'password123',
        role: 'PRO',
        activeMode: 'PRO',
        division: 'Nakawa',
        neighborhood: 'Bugolobi, Spring Rd',
        momoProvider: 'MTN',
        momoNumber: '+256782998877',
        isVerified: true,
        proId: 'pro_1'
      }
    ],
    pros: [
      {
        id: 'pro_1',
        userId: 'user_pro_1',
        businessName: 'Mukasa Master Plumbers Ltd',
        category: 'Plumbing',
        bio: 'Licensed master plumber with 12+ years fixing booster pumps, overhead Sintex tanks, solar heaters, and pipe bursts across Kampala.',
        experienceYears: 12,
        baseLocation: 'Bugolobi & Luzira',
        divisions: ['Nakawa', 'Central', 'Makindye'],
        tradeLicenseLabel: 'KCCA & DIT Certified Plumber',
        rating: 4.8,
        reviewCount: 89,
        baseRateUgx: 90000,
        rateLabel: 'callout',
        isAvailable: true,
        availableBalanceUgx: 340000,
        escrowBalanceUgx: 0,
        avgResponseMins: 14,
        quotesSentBaseline: 24,
        jobsWonBaseline: 16,
        unlockedJobIds: ['job_seed_1'],
        workPhoto: 'https://images.unsplash.com/photo-1581244277943-fe4a9c777189?w=800',
        services: [
          { id: 'svc_1', title: 'Booster Pump & Pressure Fix', price: 90000, unit: 'callout', desc: 'Diagnostics, pressure switch recalibration & wiring.' },
          { id: 'svc_2', title: 'Overhead Tank Installation', price: 150000, unit: 'starting', desc: 'Piping, float valve & stand mount.' },
          { id: 'svc_3', title: 'Fixture & Pipe Leak Repair', price: 60000, unit: 'callout', desc: 'Basin mixers, toilets & PPR/PVC joints.' }
        ],
        reviews: [
          { author: 'Eng. Brian K.', neighborhood: 'Muyenga', rating: 5, text: 'Fixed our booster pump in under 2 hours. Transparent pricing.' },
          { author: 'Sarah T.', neighborhood: 'Kololo', rating: 5, text: 'Clean solar water heater installation, zero mess left behind.' }
        ]
      },
      {
        id: 'pro_2',
        userId: 'seed_pro_2',
        businessName: 'Kigozi Electro & Solar',
        category: 'Electrical',
        bio: 'ERA Class B certified technician for Yaka pre-paid submetering, solar inverter backups, and distribution board rewiring.',
        experienceYears: 8,
        baseLocation: 'Kololo & Nakasero',
        divisions: ['Central', 'Nakawa', 'Kawempe'],
        tradeLicenseLabel: 'ERA Class B Licensed',
        rating: 5.0,
        reviewCount: 112,
        baseRateUgx: 100000,
        rateLabel: 'assessment',
        isAvailable: true,
        availableBalanceUgx: 150000,
        escrowBalanceUgx: 0,
        avgResponseMins: 11,
        quotesSentBaseline: 30,
        jobsWonBaseline: 23,
        unlockedJobIds: [],
        workPhoto: 'https://images.unsplash.com/photo-1621905252507-b35492cc74b4?w=800',
        services: [
          { id: 'svc_4', title: 'Yaka & Breaker Tripping Diagnostic', price: 100000, unit: 'assessment', desc: 'Insulation test & main breaker inspection.' },
          { id: 'svc_5', title: '3kVA Hybrid Solar Inverter Setup', price: 450000, unit: 'per system', desc: 'Inverter mounting, changeover switch & earthing.' }
        ],
        reviews: [
          { author: 'David O.', neighborhood: 'Kololo', rating: 5, text: 'Solved a recurring breaker trip in 40 minutes.' }
        ]
      },
      {
        id: 'pro_3',
        userId: 'seed_pro_3',
        businessName: 'Kampala Sparkle Cleaning',
        category: 'Cleaning',
        bio: 'Eco-cleaning, deep sanitization, sofa shampooing & post-tenancy handovers across Kampala residential estates.',
        experienceYears: 6,
        baseLocation: 'Ntinda & Naguru',
        divisions: ['Nakawa', 'Central'],
        tradeLicenseLabel: 'KCCA Sanitation Registered',
        rating: 4.9,
        reviewCount: 142,
        baseRateUgx: 75000,
        rateLabel: 'visit',
        isAvailable: true,
        availableBalanceUgx: 60000,
        escrowBalanceUgx: 0,
        avgResponseMins: 18,
        quotesSentBaseline: 40,
        jobsWonBaseline: 28,
        unlockedJobIds: [],
        workPhoto: 'https://images.unsplash.com/photo-1581578731548-c64695cc6952?w=800',
        services: [
          { id: 'svc_6', title: '2-Bedroom Deep Clean', price: 75000, unit: 'visit', desc: 'Bathrooms, kitchen degreasing, tiles & windows.' },
          { id: 'svc_7', title: '4-Bedroom Post-Tenancy Clean', price: 250000, unit: 'full home', desc: 'Full home steam sanitization and floor scrubbing.' }
        ],
        reviews: [
          { author: 'Grace M.', neighborhood: 'Naguru', rating: 5, text: 'Punctual crew and spotless kitchen work.' }
        ]
      },
      {
        id: 'pro_4',
        userId: 'seed_pro_4',
        businessName: 'Seven Hills Compound Care',
        category: 'Compound',
        bio: 'Paspalum lawn mowing, hedge trimming, weed suppression, and residential compound maintenance.',
        experienceYears: 5,
        baseLocation: 'Muyenga & Kansanga',
        divisions: ['Makindye', 'Rubaga'],
        tradeLicenseLabel: 'DIT Landscape Verified',
        rating: 4.7,
        reviewCount: 64,
        baseRateUgx: 60000,
        rateLabel: 'session',
        isAvailable: true,
        availableBalanceUgx: 45000,
        escrowBalanceUgx: 0,
        avgResponseMins: 26,
        quotesSentBaseline: 15,
        jobsWonBaseline: 8,
        unlockedJobIds: [],
        workPhoto: 'https://images.unsplash.com/photo-1558904541-efa8c4a08931?w=800',
        services: [
          { id: 'svc_8', title: 'Lawn Mowing & Hedge Trim', price: 60000, unit: 'session', desc: 'Standard 50x100ft plot trim and disposal.' }
        ],
        reviews: []
      },
      {
        id: 'pro_5',
        userId: 'seed_pro_5',
        businessName: 'Mugisha Precision Painters',
        category: 'Painting',
        bio: 'Interior and exterior Sadolin/Plascon finishes, damp-proofing, and wall crack skimming.',
        experienceYears: 7,
        baseLocation: 'Rubaga & Mengo',
        divisions: ['Rubaga', 'Central', 'Kawempe'],
        tradeLicenseLabel: 'ID & Trade Verified',
        rating: 4.8,
        reviewCount: 31,
        baseRateUgx: 120000,
        rateLabel: 'per room',
        isAvailable: true,
        availableBalanceUgx: 50000,
        escrowBalanceUgx: 0,
        avgResponseMins: 22,
        quotesSentBaseline: 12,
        jobsWonBaseline: 7,
        unlockedJobIds: [],
        workPhoto: 'https://images.unsplash.com/photo-1562259949-e8e7689d7828?w=800',
        services: [
          { id: 'svc_9', title: 'Single Room 2-Coat Silk Finish', price: 120000, unit: 'per room', desc: 'Wall sanding, crack filler & 2 coats.' }
        ],
        reviews: []
      },
      {
        id: 'pro_6',
        userId: 'seed_pro_6',
        businessName: 'Katwe Rapid Plumbing',
        category: 'Plumbing',
        bio: 'Fast-response emergency pipe repairs, sink unblocking, and bathroom fittings across Makindye and Central.',
        experienceYears: 5,
        baseLocation: 'Katwe & Muyenga',
        divisions: ['Makindye', 'Central', 'Rubaga'],
        tradeLicenseLabel: 'DIT Certified Plumber',
        rating: 4.5,
        reviewCount: 28,
        baseRateUgx: 70000,
        rateLabel: 'callout',
        isAvailable: true,
        availableBalanceUgx: 80000,
        escrowBalanceUgx: 0,
        avgResponseMins: 35,
        quotesSentBaseline: 14,
        jobsWonBaseline: 6,
        unlockedJobIds: ['job_seed_1', 'job_seed_3'],
        workPhoto: 'https://images.unsplash.com/photo-1581244277943-fe4a9c777189?w=800',
        subscriptionStatus: 'ACTIVE', // 'ACTIVE', 'GRACE_PERIOD', 'FROZEN', 'DISQUALIFIED'
        subscriptionFeeUgx: 20000,
        subscriptionDueDate: '2026-04-15',
        graceDaysLeft: 3,
        reminderSent: false,
        services: [
          { id: 'svc_10', title: 'Emergency Leak & Drain Unblock', price: 70000, unit: 'callout', desc: 'Kitchen, bathroom & septic line clearing.' }
        ],
        reviews: [
          { author: 'Martin B.', neighborhood: 'Kansanga', rating: 5, text: 'Arrived quickly and cleared our blocked main line.' }
        ]
      }
    ],
    jobs: [
      {
        id: 'job_seed_1',
        customerId: 'user_cust_1',
        customerName: 'Brian K.',
        category: 'Plumbing',
        title: 'Overhead 2000L water tank pipe leak',
        description: 'PVC joint from rooftop tank is leaking into ceiling crawlspace. Need heavy-duty pipe replacement today.',
        photo: null,
        division: 'Nakawa',
        neighborhood: 'Bugolobi, Spring Rd',
        timing: 'TODAY',
        budgetUgx: 180000,
        targetProId: null,
        status: 'OPEN',
        createdAt: Date.now() - 1000 * 60 * 45
      },
      {
        id: 'job_seed_2',
        customerId: 'seed_cust_2',
        customerName: 'Patrick S.',
        category: 'Plumbing',
        title: 'Bathroom shower mixer valve installation',
        description: 'Replacing old dual taps with concealed mixer valve. Tiles already cut and fixtures are on site.',
        photo: null,
        division: 'Central',
        neighborhood: 'Nakasero Hill',
        timing: 'TODAY',
        budgetUgx: 120000,
        targetProId: null,
        status: 'OPEN',
        createdAt: Date.now() - 1000 * 60 * 12
      },
      {
        id: 'job_seed_3',
        customerId: 'seed_cust_3',
        customerName: 'Amina K.',
        category: 'Plumbing',
        title: 'Booster pump pressure switch replacement',
        description: 'Pedrollo pump keeps cycling every 10 seconds. Looking for a verified plumber in Muyenga today.',
        photo: null,
        division: 'Makindye',
        neighborhood: 'Muyenga Tank Hill',
        timing: 'THIS_WEEK',
        budgetUgx: 140000,
        targetProId: null,
        status: 'OPEN',
        createdAt: Date.now() - 1000 * 60 * 75
      }
    ],
    quotes: [
      {
        id: 'quote_seed_1',
        jobId: 'job_seed_1',
        proId: 'pro_1',
        amountUgx: 175000,
        arrivalEta: 'Today, in 2 hrs',
        warranty: '30-day warranty',
        note: 'I have heavy-gauge PPR and PVC pipe cutters in my van and can finish today.',
        leadCostUgx: 7500,
        responseMinutes: 14,
        status: 'PENDING',
        createdAt: Date.now() - 1000 * 60 * 31
      },
      {
        id: 'quote_seed_2',
        jobId: 'job_seed_1',
        proId: 'pro_6',
        amountUgx: 165000,
        arrivalEta: 'Today, 4:00 PM',
        warranty: '14-day warranty',
        note: 'Can replace the rooftop PVC elbow and seal the ceiling joint this afternoon.',
        leadCostUgx: 8500,
        responseMinutes: 38,
        status: 'PENDING',
        createdAt: Date.now() - 1000 * 60 * 7
      },
      {
        id: 'quote_seed_3',
        jobId: 'job_seed_3',
        proId: 'pro_6',
        amountUgx: 135000,
        arrivalEta: 'Today, in 2 hrs',
        warranty: '14-day warranty',
        note: 'We stock genuine Pedrollo pressure switches and check non-return valves.',
        leadCostUgx: 7000,
        responseMinutes: 29,
        status: 'PENDING',
        createdAt: Date.now() - 1000 * 60 * 46
      }
    ],
    bookings: [],
    walletTx: [
      {
        id: 'tx_1',
        proId: 'pro_1',
        type: 'ESCROW_RELEASE',
        amountUgx: 150000,
        title: 'Escrow Release · Overhead Tank Install',
        meta: '2 days ago · MTN MoMo'
      },
      {
        id: 'tx_2',
        proId: 'pro_1',
        type: 'WITHDRAWAL',
        amountUgx: 80000,
        title: 'Withdrawal to MTN (+256782998877)',
        meta: 'Yesterday · Completed'
      },
      {
        id: 'tx_3',
        proId: 'pro_1',
        type: 'LEAD_FEE',
        amountUgx: 7500,
        title: 'Lead Unlock · Overhead 2000L water tank pipe leak',
        meta: '45m ago · Nakawa (1.25x)'
      }
    ]
  };
}
