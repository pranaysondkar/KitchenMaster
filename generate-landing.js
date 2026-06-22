const fs = require('fs');
const path = require('path');

const distDir = path.join(__dirname, 'dist');
if (!fs.existsSync(distDir)) {
    fs.mkdirSync(distDir, { recursive: true });
}

const htmlContent = `<!DOCTYPE html>
<html lang="en" class="h-full">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>KitchenMaster Atelier — Professional-Grade Android Culinary Studio</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=JetBrains+Mono:wght@400;700&family=Plus+Jakarta+Sans:wght@300;400;500;600;700;800&display=swap" rel="stylesheet">
    <script>
        tailwind.config = {
            theme: {
                extend: {
                    fontFamily: {
                        sans: ['Plus Jakarta Sans', 'sans-serif'],
                        mono: ['JetBrains Mono', 'monospace'],
                    },
                    colors: {
                        slate: {
                            950: '#0B0F19',
                            900: '#111827',
                            800: '#1F2937',
                            700: '#374151',
                            400: '#9CA3AF',
                            300: '#D1D5DB',
                            100: '#F3F4F6',
                        },
                        atelier: {
                            red: '#FF4B4B',
                            green: '#2EC4B6',
                            emerald: '#10B981',
                            accent: '#FF4B4B',
                        }
                    }
                }
            }
        }
    </script>
    <style>
        body {
            background-color: #0B0F19;
            color: #F3F4F6;
        }
        .gradient-glow {
            background: radial-gradient(circle at 50% -20%, rgba(255, 75, 75, 0.15) 0%, rgba(11, 15, 25, 0) 60%);
        }
    </style>
</head>
<body class="font-sans antialiased min-h-full flex flex-col justify-between gradient-glow">
    <!-- Main Content Wrapper -->
    <main class="max-w-6xl mx-auto px-6 py-12 md:py-24 w-full flex-grow flex flex-col justify-center">
        <!-- Brand Header -->
        <header class="flex items-center justify-between mb-16 animate-fade-in">
            <div class="flex items-center gap-3">
                <div class="w-10 h-10 rounded-xl bg-gradient-to-tr from-atelier-red to-orange-500 flex items-center justify-center shadow-lg shadow-atelier-red/20">
                    <!-- Minimalist chef hat / recipe vector -->
                    <svg class="w-6 h-6 text-white" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253" />
                    </svg>
                </div>
                <div>
                    <h1 class="text-xl font-bold tracking-tight text-white font-mono">KitchenMaster</h1>
                    <p class="text-xs text-slate-400 uppercase tracking-wider font-mono">Atelier Ecosystem</p>
                </div>
            </div>
            <span class="inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-xs font-medium bg-slate-800 text-slate-300 border border-slate-700/50 font-mono">
                <span class="w-2 h-2 rounded-full bg-atelier-green animate-pulse"></span>
                v1.0.0 Stable
            </span>
        </header>

        <!-- Main Hero Section -->
        <div class="grid grid-cols-1 lg:grid-cols-12 gap-12 items-center mb-20">
            <div class="lg:col-span-7 flex flex-col justify-center">
                <h2 class="text-4xl md:text-5xl lg:text-6xl font-extrabold text-white tracking-tight leading-tight mb-6">
                    A professional-grade <br>
                    <span class="text-transparent bg-clip-text bg-gradient-to-r from-atelier-red via-orange-400 to-amber-300">
                        culinary studio
                    </span>
                    at your fingertips.
                </h2>
                <p class="text-lg text-slate-300 font-light mb-8 leading-relaxed max-w-xl">
                    Track your kitchen provisions with precision, architect weekly meal strategy, and generate master-level recipes — powered by Gemini AI. Experience the craft on Android in a sophisticated slate-themed environment.
                </p>

                <!-- Download Actions -->
                <div class="flex flex-col sm:flex-row items-stretch sm:items-center gap-4">
                    <a id="download-btn" href="app-debug.apk" class="inline-flex items-center justify-center px-8 py-4 rounded-xl text-base font-semibold text-white bg-gradient-to-r from-atelier-red to-orange-600 hover:from-atelier-red/90 hover:to-orange-600/90 shadow-lg shadow-atelier-red/25 transition-all transform hover:-translate-y-0.5 active:translate-y-0 duration-150 group">
                        <svg class="w-5 h-5 mr-3 text-white transform group-hover:translate-y-0.5 transition-transform duration-150" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2.5">
                            <path stroke-linecap="round" stroke-linejoin="round" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4" />
                        </svg>
                        Download Android APK
                    </a>
                    <div class="text-center sm:text-left">
                        <span class="block text-sm font-medium text-slate-300 font-mono">app-debug.apk</span>
                        <span class="block text-xs text-slate-500 font-mono">Compatible with Android 8.0+ (API 26)</span>
                    </div>
                </div>
            </div>

            <!-- Interative Device Mockup -->
            <div class="lg:col-span-5 flex justify-center">
                <div class="relative w-72 h-[580px] bg-slate-900 rounded-[40px] border-8 border-slate-800 shadow-2xl overflow-hidden flex flex-col justify-between p-4 shadow-slate-950/80">
                    <!-- Camera Punch hole -->
                    <div class="absolute top-2.5 left-1/2 transform -translate-x-1/2 w-3.5 h-3.5 bg-black rounded-full z-20"></div>
                    
                    <!-- App Interface Simulation -->
                    <div class="flex-grow flex flex-col justify-between bg-slate-950 rounded-[28px] overflow-hidden p-4 relative border border-slate-800">
                        <!-- Simulated Navigation Row -->
                        <div class="flex items-center justify-between border-b border-slate-900 pb-2 mb-3">
                            <span class="text-[10px] text-slate-400 font-mono">ATELIER</span>
                            <span class="text-[10px] text-slate-500 font-mono">SYS_OK</span>
                        </div>

                        <!-- Active Screen Simulated Content -->
                        <div class="flex-grow flex flex-col justify-between">
                            <div>
                                <h4 class="text-sm font-bold text-white mb-2">Active Strategic Plan</h4>
                                <div class="bg-slate-900/60 border border-slate-800/80 rounded-xl p-2.5 mb-2">
                                    <div class="flex justify-between items-center mb-1">
                                        <span class="text-[10px] uppercase font-mono text-atelier-red">Tonight</span>
                                        <span class="inline-flex px-1.5 py-0.5 rounded bg-atelier-green/10 text-atelier-green text-[8px] font-mono">AI Optimised</span>
                                    </div>
                                    <p class="text-xs font-semibold text-white">Classic Herb-Crusted Sirloin</p>
                                    <p class="text-[10px] text-slate-400 mt-1">Sourced from existing provisions ledger (Garlic, Rosemary, Steak).</p>
                                </div>
                                <div class="bg-slate-900/60 border border-slate-850 rounded-xl p-2.5">
                                    <h5 class="text-[11px] font-bold text-white mb-1">Provisions Ledger</h5>
                                    <div class="flex justify-between text-[10px] text-slate-300 py-0.5 border-b border-slate-850">
                                        <span>Beef Sirloin</span>
                                        <span class="font-mono text-atelier-green">500g</span>
                                    </div>
                                    <div class="flex justify-between text-[10px] text-slate-300 py-0.5 border-b border-slate-850">
                                        <span>Fresh Rosemary</span>
                                        <span class="font-mono text-atelier-green">3 sprigs</span>
                                    </div>
                                    <div class="flex justify-between text-[10px] text-slate-300 py-0.5">
                                        <span>Butter</span>
                                        <span class="font-mono text-atelier-green">200g</span>
                                    </div>
                                </div>
                            </div>

                            <!-- Bottom bar controls simulate -->
                            <div class="mt-4 pt-2 border-t border-slate-900">
                                <div class="grid grid-cols-4 gap-1 text-center">
                                    <div class="text-[9px] text-slate-400 font-mono py-1 rounded bg-slate-900 border border-slate-800/50">Stock</div>
                                    <div class="text-[9px] text-white font-mono py-1 rounded bg-atelier-red border border-atelier-red/20 font-bold">Plan</div>
                                    <div class="text-[9px] text-slate-400 font-mono py-1 rounded bg-slate-900 border border-slate-800/50">Recipe</div>
                                    <div class="text-[9px] text-slate-400 font-mono py-1 rounded bg-slate-900 border border-slate-800/50">Cart</div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- Capability Blocks -->
        <section class="mb-12">
            <h3 class="text-xs uppercase tracking-widest text-slate-500 font-semibold font-mono mb-6 text-center">Architectural Foundations</h3>
            <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
                <!-- Card 1 -->
                <div class="bg-slate-900/40 border border-slate-800/60 rounded-2xl p-6 hover:border-slate-700/80 transition-colors duration-150">
                    <div class="w-10 h-10 rounded-lg bg-atelier-red/10 border border-atelier-red/20 flex items-center justify-center mb-4 text-atelier-red">
                        <svg class="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                            <path stroke-linecap="round" stroke-linejoin="round" d="M19 11H5m14 0a2 2 0 012 2v6a2 2 0 01-2 2H5a2 2 0 01-2-2v-6a2 2 0 012-2m14 0V9a2 2 0 00-2-2M5 11V9a2 2 0 012-2m0 0V5a2 2 0 012-2h6a2 2 0 012 2v2M7 7h10" />
                        </svg>
                    </div>
                    <h4 class="text-lg font-bold text-white mb-2">Provisions Engine</h4>
                    <p class="text-sm text-slate-400 leading-relaxed">
                        Never guess what's in your pantry. Track provisions, weight ledger, and expirations through an organized inventory dashboard.
                    </p>
                </div>

                <!-- Card 2 -->
                <div class="bg-slate-900/40 border border-slate-800/60 rounded-2xl p-6 hover:border-slate-700/80 transition-colors duration-150">
                    <div class="w-10 h-10 rounded-lg bg-emerald-500/10 border border-emerald-500/20 flex items-center justify-center mb-4 text-atelier-green">
                        <svg class="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                            <path stroke-linecap="round" stroke-linejoin="round" d="M13 10V3L4 14h7v7l9-11h-7z" />
                        </svg>
                    </div>
                    <h4 class="text-lg font-bold text-white mb-2">AI Culinary AI Agent</h4>
                    <p class="text-sm text-slate-400 leading-relaxed">
                        Formulate Michelin-star level recipes using only details of in-stock provisions. Gemini dynamically structures gourmet preparation logic.
                    </p>
                </div>

                <!-- Card 3 -->
                <div class="bg-slate-900/40 border border-slate-800/60 rounded-2xl p-6 hover:border-slate-700/80 transition-colors duration-150">
                    <div class="w-10 h-10 rounded-lg bg-orange-500/10 border border-orange-500/20 flex items-center justify-center mb-4 text-orange-400">
                        <svg class="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                            <path stroke-linecap="round" stroke-linejoin="round" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
                        </svg>
                    </div>
                    <h4 class="text-lg font-bold text-white mb-2">Strategic Planner</h4>
                    <p class="text-sm text-slate-400 leading-relaxed">
                        Map weekly meals securely on a chronological agenda. Synchronize meal prep and generate unified shopping lists for pending ingredients.
                    </p>
                </div>
            </div>
        </section>
    </main>

    <!-- Professional Slate Footer -->
    <footer class="border-t border-slate-800/80 bg-slate-950/80 py-8 text-center text-slate-500 text-xs font-mono">
        <div class="max-w-6xl mx-auto px-6 flex flex-col sm:flex-row items-center justify-between gap-4">
            <div>
                &copy; 2026 KitchenMaster Atelier. Designed in AI Studio.
            </div>
            <div class="flex items-center gap-4">
                <span>SDK 36 Target</span>
                <span>•</span>
                <span>Jetpack Compose UI</span>
                <span>•</span>
                <span>Gemini API Integrated</span>
            </div>
        </div>
    </footer>
</body>
</html>`;

fs.writeFileSync(path.join(distDir, 'index.html'), htmlContent, 'utf-8');
console.log('✅ Landed HTML generated successfully at dist/index.html');
