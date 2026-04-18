import React, { useState, useEffect, useMemo } from 'react';
import { 
  Plus, 
  Search, 
  Trash2, 
  ChevronRight, 
  ChefHat, 
  Refrigerator, 
  Heart, 
  ShoppingCart, 
  X, 
  Loader2, 
  Filter,
  LogOut,
  User as UserIcon,
  CheckCircle2,
  Circle,
  Calendar,
  Sparkles,
  ExternalLink,
  History
} from 'lucide-react';
import { 
  collection, 
  query, 
  onSnapshot, 
  addDoc, 
  deleteDoc, 
  doc, 
  updateDoc,
  serverTimestamp,
  getDocFromServer 
} from 'firebase/firestore';
import { onAuthStateChanged, User, signOut } from 'firebase/auth';
import { motion, AnimatePresence } from 'motion/react';
import { db, auth, signInWithGoogle } from './lib/firebase';
import { Card, IOSButton, IOSInput } from './components/iOSComponents';
import { cn } from './lib/utils';
import { 
  generateRecipesFromIngredients, 
  generateMealPlan, 
  generateShoppingSuggestions,
  categorizeIngredient,
  GeneratedRecipe,
  MealPlanDay
} from './services/geminiService';

// --- Types ---
interface Ingredient {
  id: string;
  name: string;
  category: string;
  categoryIcon?: string;
  amount: number;
  unit: string;
}

interface ShoppingItem {
  id: string;
  name: string;
  amount?: string;
  unit?: string;
  checked: boolean;
}

// --- Constants ---
const INGREDIENT_SUGGESTIONS = [
  'Milk', 'Eggs', 'Butter', 'Flour', 'Sugar', 'Salt', 'Chicken', 'Beef', 'Pork', 'Salmon', 
  'Tomato', 'Onion', 'Garlic', 'Potato', 'Carrot', 'Spinach', 'Broccoli', 'Pasta', 'Rice', 
  'Olive Oil', 'Black Pepper', 'Lemon', 'Cheese', 'Yogurt', 'Bread'
].sort();

const UNIT_OPTIONS = ['g', 'kg', 'ml', 'l', 'pcs', 'oz', 'lb', 'tsp', 'tbsp', 'cup', 'pinch'];

// --- Main App Component ---
export default function App() {
  const [user, setUser] = useState<User | null>(null);
  const [loading, setLoading] = useState(true);
  const [activeTab, setActiveTab] = useState('inventory');
  const [inventory, setInventory] = useState<Ingredient[]>([]);
  const [favorites, setFavorites] = useState<GeneratedRecipe[]>([]);
  const [cookedHistory, setCookedHistory] = useState<(GeneratedRecipe & { cookedAt: any })[]>([]);
  const [shoppingList, setShoppingList] = useState<ShoppingItem[]>([]);
  const [searchQuery, setSearchQuery] = useState("");
  const [isAddingIngredient, setIsAddingIngredient] = useState(false);
  const [isGenerating, setIsGenerating] = useState(false);
  const [generatedRecipes, setGeneratedRecipes] = useState<GeneratedRecipe[]>([]);
  const [activeRecipe, setActiveRecipe] = useState<GeneratedRecipe | null>(null);
  const [mealPlan, setMealPlan] = useState<MealPlanDay[]>([]);
  const [isGeneratingMealPlan, setIsGeneratingMealPlan] = useState(false);
  const [isSuggestingGroceries, setIsSuggestingGroceries] = useState(false);
  const [isAutoCategorizing, setIsAutoCategorizing] = useState(false);
  const [selectedCuisine, setSelectedCuisine] = useState<string>('All');
  const [customCategories, setCustomCategories] = useState<{name: string, icon: string}[]>([]);

  // New Ingredient Input State
  const [newIngredient, setNewIngredient] = useState({ name: '', category: 'Pantry', icon: '🥫', amount: '1', unit: 'pcs' });
  const [nameSuggestions, setNameSuggestions] = useState<string[]>([]);
  const [showUnitDropdown, setShowUnitDropdown] = useState(false);

  const handleAutoCategorize = async () => {
    if (!newIngredient.name.trim()) return;
    setIsAutoCategorizing(true);
    const result = await categorizeIngredient(newIngredient.name);
    setNewIngredient({ ...newIngredient, category: result.category, icon: result.icon });
    setIsAutoCategorizing(false);
  };

  const handleNameChange = (val: string) => {
    setNewIngredient({ ...newIngredient, name: val });
    if (val.trim()) {
      const filtered = INGREDIENT_SUGGESTIONS.filter(item => 
        item.toLowerCase().startsWith(val.toLowerCase()) && item.toLowerCase() !== val.toLowerCase()
      );
      setNameSuggestions(filtered);
    } else {
      setNameSuggestions([]);
    }
  };

  // --- Firebase Subscriptions ---
  useEffect(() => {
    const unsubscribe = onAuthStateChanged(auth, async (u) => {
      setUser(u);
      setLoading(false);
      
      if (u) {
        // Sync user document
        const userDocRef = doc(db, 'users', u.uid);
        try {
          const userSnap = await getDocFromServer(userDocRef);
          if (!userSnap.exists()) {
            // Use updateDoc or setDoc but here we need to create it
            // Based on rules: data must have uid and email
            await updateDoc(userDocRef, {
              uid: u.uid,
              email: u.email || '',
              displayName: u.displayName || '',
              lastLogin: serverTimestamp()
            }).catch(async (e) => {
               // If it doesn't exist, updateDoc fails, so we setDoc
               const { setDoc } = await import('firebase/firestore');
               await setDoc(userDocRef, {
                 uid: u.uid,
                 email: u.email || '',
                 displayName: u.displayName || '',
                 createdAt: serverTimestamp()
               });
            });
          }
        } catch (e) {
          console.error("Error syncing user profile:", e);
        }
      }
    });
    return unsubscribe;
  }, []);

  useEffect(() => {
    if (!user) return;

    // Inventory
    const invQuery = query(collection(db, `users/${user.uid}/inventory`));
    const unsubInv = onSnapshot(invQuery, (snap) => {
      setInventory(snap.docs.map(d => ({ id: d.id, ...d.data() } as Ingredient)));
    });

    // Favorites
    const favQuery = query(collection(db, `users/${user.uid}/favorites`));
    const unsubFav = onSnapshot(favQuery, (snap) => {
      setFavorites(snap.docs.map(d => ({ id: d.id, ...d.data() } as GeneratedRecipe)));
    });

    // Shopping List
    const shopQuery = query(collection(db, `users/${user.uid}/shoppingList`));
    const unsubShop = onSnapshot(shopQuery, (snap) => {
      setShoppingList(snap.docs.map(d => ({ id: d.id, ...d.data() } as ShoppingItem)));
    });

    // Cooked History
    const historyQuery = query(collection(db, `users/${user.uid}/cookedHistory`));
    const unsubHistory = onSnapshot(historyQuery, (snap) => {
      const history = snap.docs.map(d => ({ id: d.id, ...d.data() } as any));
      // Sort by date client-side for immediate consistency
      setCookedHistory(history.sort((a, b) => (b.cookedAt?.seconds || 0) - (a.cookedAt?.seconds || 0)));
    });

    return () => {
      unsubInv();
      unsubFav();
      unsubShop();
      unsubHistory();
    };
  }, [user]);

  // --- Handlers ---
  const handleAddIngredient = async () => {
    if (!user || !newIngredient.name) return;
    try {
      await addDoc(collection(db, `users/${user.uid}/inventory`), {
        ...newIngredient,
        amount: parseFloat(String(newIngredient.amount)) || 1,
        createdAt: serverTimestamp()
      });
      setNewIngredient({ name: '', category: 'Pantry', icon: '🥫', amount: '1', unit: 'pcs' });
      setIsAddingIngredient(false);
    } catch (err) {
      console.error(err);
    }
  };

  const handleICookedThis = async (recipe: GeneratedRecipe) => {
    if (!user) return;
    // Attempt to decrement inventory
    for (const reqIng of recipe.ingredients) {
      const invItem = inventory.find(i => i.name.toLowerCase().includes(reqIng.name.toLowerCase()) || reqIng.name.toLowerCase().includes(i.name.toLowerCase()));
      if (invItem) {
        const reqAmt = parseFloat(reqIng.amount) || 1;
        const newAmt = Math.max(0, invItem.amount - reqAmt);
        if (newAmt === 0) {
          await deleteDoc(doc(db, `users/${user.uid}/inventory`, invItem.id));
        } else {
          await updateDoc(doc(db, `users/${user.uid}/inventory`, invItem.id), {
            amount: newAmt
          });
        }
      }
    }
    setActiveRecipe(null);
    setActiveTab('inventory');
    
    // Save to history
    try {
      await addDoc(collection(db, `users/${user.uid}/cookedHistory`), {
        ...recipe,
        cookedAt: serverTimestamp()
      });
    } catch (err) {
      console.error("Error saving to history:", err);
    }

    alert("Inventory updated! Enjoy your meal.");
  };

  const handleDeleteIngredient = async (id: string) => {
    if (!user) return;
    try {
      await deleteDoc(doc(db, `users/${user.uid}/inventory`, id));
    } catch (err) {
      console.error(err);
    }
  };

  const handleToggleShopping = async (item: ShoppingItem) => {
    if (!user) return;
    try {
      await updateDoc(doc(db, `users/${user.uid}/shoppingList`, item.id), {
        checked: !item.checked
      });
    } catch (err) {
      console.error(err);
    }
  };

  const handleAddToShopping = async (name: string) => {
    if (!user) return;
    await addDoc(collection(db, `users/${user.uid}/shoppingList`), {
      name,
      checked: false,
      createdAt: serverTimestamp()
    });
  };

  const handleGetRecipes = async () => {
    if (inventory.length === 0) return;
    setIsGenerating(true);
    const names = inventory.map(i => i.name);
    const recipes = await generateRecipesFromIngredients(names, selectedCuisine === 'All' ? undefined : selectedCuisine);
    setGeneratedRecipes(recipes);
    setIsGenerating(false);
    setActiveTab('recipes');
  };

  const handleGenerateMealPlan = async () => {
    if (inventory.length === 0) return;
    setIsGeneratingMealPlan(true);
    const names = inventory.map(i => i.name);
    const plan = await generateMealPlan(names);
    setMealPlan(plan);
    setIsGeneratingMealPlan(false);
  };

  const handleAISuggestions = async () => {
    if (!user) return;
    setIsSuggestingGroceries(true);
    const names = inventory.map(i => i.name);
    const suggestions = await generateShoppingSuggestions(names);
    for (const item of suggestions) {
      await addDoc(collection(db, `users/${user.uid}/shoppingList`), {
        name: item,
        checked: false,
        createdAt: serverTimestamp()
      });
    }
    setIsSuggestingGroceries(false);
  };

  const handleSaveFavorite = async (recipe: GeneratedRecipe) => {
    if (!user) return;
    await addDoc(collection(db, `users/${user.uid}/favorites`), {
      ...recipe,
      savedAt: serverTimestamp()
    });
  };

  const handleLogout = () => signOut(auth);

  // --- Filtering ---
  const filteredRecipes = useMemo(() => {
    let list: any[] = [];
    if (activeTab === 'favorites') list = favorites;
    else if (activeTab === 'history') list = cookedHistory;
    else list = generatedRecipes;
    
    if (!searchQuery) return list;
    const lower = searchQuery.toLowerCase();
    return list.filter(r => 
      r.title.toLowerCase().includes(lower) || 
      r.cuisine.toLowerCase().includes(lower) ||
      r.dietary.some(d => d.toLowerCase().includes(lower))
    );
  }, [activeTab, favorites, generatedRecipes, searchQuery]);

  // --- Render Helpers ---
  if (loading) {
    return (
      <div className="h-screen w-screen flex items-center justify-center bg-[#F2F2F7]">
        <Loader2 className="animate-spin text-[#007AFF]" size={40} />
      </div>
    );
  }

  if (!user) {
    return (
      <div className="h-screen w-screen flex flex-col items-center justify-center bg-white p-8">
        <div className="w-20 h-20 bg-[#007AFF] rounded-3xl flex items-center justify-center shadow-lg mb-8">
          <ChefHat className="text-white" size={40} />
        </div>
        <h1 className="text-3xl font-bold text-gray-900 mb-2">KitchenMaster</h1>
        <p className="text-[#8E8E93] text-center mb-12">Track your kitchen and unlock a world of delicious recipes with AI.</p>
        <IOSButton onClick={signInWithGoogle} className="w-full max-w-xs">
          Sign in with Google
        </IOSButton>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-transparent pb-32">
      {/* Header */}
      <header className="sticky top-0 z-40 glass-morphism !border-t-0 !border-x-0 rounded-b-[32px] px-6 pt-12 pb-6">
        <div className="flex justify-between items-center mb-6">
          <div>
            <h1 className="text-[32px] font-[800] tracking-[-0.5px] text-gray-900 leading-tight">
              {activeTab === 'inventory' && "My Kitchen"}
              {activeTab === 'recipes' && "AI Recipes"}
              {activeTab === 'mealPlan' && "Meal Plan"}
              {activeTab === 'history' && "Cooked History"}
              {activeTab === 'favorites' && "Favorites"}
              {activeTab === 'shopping' && "Shopping List"}
            </h1>
            <p className="text-[14px] text-ios-gray font-medium mt-1">
              {activeTab === 'inventory' && `You have ${inventory.length} ingredients ready`}
              {activeTab === 'recipes' && "AI-curated meals for you"}
              {activeTab === 'mealPlan' && "Your culinary roadmap"}
              {activeTab === 'history' && "Memories of meals past"}
            </p>
          </div>
          <button onClick={handleLogout} className="p-3 bg-black/5 rounded-full text-ios-blue active:scale-95 transition-all">
            <LogOut size={22} />
          </button>
        </div>
        
        {/* Search Bar */}
        {(activeTab === 'recipes' || activeTab === 'favorites' || activeTab === 'inventory') && (
          <div className="relative">
            <Search className="absolute left-4 top-1/2 -translate-y-1/2 text-ios-gray" size={20} />
            <input 
              type="text"
              placeholder={activeTab === 'inventory' ? "Search pantry..." : "Search recipes, cuisine..."}
              className="w-full bg-black/5 rounded-2xl py-3.5 pl-12 pr-4 text-[16px] font-medium focus:outline-none focus:ring-2 focus:ring-ios-blue/20 transition-all placeholder:text-ios-gray/60"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
            />
          </div>
        )}
      </header>

      {/* Main Content */}
      <main className="px-6 py-8 h-full max-w-4xl mx-auto">
        <AnimatePresence mode="wait">
          {activeTab === 'inventory' && (
            <motion.div 
              key="inventory"
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, y: -10 }}
              className="space-y-4"
            >
              <div className="flex justify-between items-center px-1">
                <p className="text-[13px] font-semibold text-[#8E8E93] uppercase tracking-wider">{inventory.length} Ingredients</p>
                <IOSButton variant="ghost" onClick={() => setIsAddingIngredient(true)} className="!p-0 !h-auto">
                  <Plus size={24} />
                </IOSButton>
              </div>

              {inventory.length === 0 ? (
                <Card className="p-8 text-center bg-white border border-[#C6C6C8]">
                  <Refrigerator className="mx-auto text-[#C6C6C8] mb-4" size={48} />
                  <p className="text-[#8E8E93] text-lg">Your kitchen is empty.</p>
                  <p className="text-sm text-[#8E8E93] mt-1">Tap + to add ingredients.</p>
                </Card>
              ) : (
                <div className="grid grid-cols-1 gap-3">
                  {inventory
                    .filter(i => i.name.toLowerCase().includes(searchQuery.toLowerCase()))
                    .map((item) => (
                      <Card key={item.id} className="flex items-center justify-between p-4 group">
                        <div className="flex items-center gap-4">
                          <div className="w-12 h-12 bg-[#F2F2F7] rounded-xl flex items-center justify-center text-xl">
                            {item.categoryIcon || getCategoryIcon(item.category)}
                          </div>
                          <div>
                            <h3 className="font-semibold text-[17px]">{item.name}</h3>
                            <p className="text-[13px] text-[#8E8E93]">{item.category} • {item.amount} {item.unit}</p>
                          </div>
                        </div>
                        <button onClick={() => handleDeleteIngredient(item.id)} className="text-[#FF3B30] opacity-0 group-hover:opacity-100 transition-opacity p-2">
                          <Trash2 size={20} />
                        </button>
                      </Card>
                    ))}
                </div>
              )}

              {inventory.length > 0 && (
                <div className="fixed bottom-28 left-6 right-6 z-40">
                  <IOSButton 
                    className="w-full h-14 !rounded-2xl shadow-xl" 
                    onClick={handleGetRecipes}
                    disabled={isGenerating}
                  >
                    {isGenerating ? <Loader2 className="animate-spin" /> : <ChefHat />}
                    {isGenerating ? "Generating Magic..." : "What can I cook?"}
                  </IOSButton>
                </div>
              )}
            </motion.div>
          )}

          {(activeTab === 'recipes' || activeTab === 'favorites' || activeTab === 'history') && (
            <motion.div 
              key={activeTab}
              initial={{ opacity: 0, x: 20 }}
              animate={{ opacity: 1, x: 0 }}
              exit={{ opacity: 0, x: -20 }}
              className="space-y-6 pb-20"
            >
              {activeTab === 'history' && (
                <div className="bg-ios-blue/5 p-4 rounded-2xl border border-ios-blue/10 mb-2">
                  <p className="text-xs font-bold text-ios-blue uppercase tracking-widest flex items-center gap-2">
                    <History size={14} />
                    Your Cooking Journey
                  </p>
                </div>
              )}
              {activeTab === 'recipes' && (
                <div className="flex gap-2 overflow-x-auto pb-2 scrollbar-hide">
                  {['All', 'Italian', 'Mexican', 'Asian', 'Indian', 'French', 'Mediterranean'].map(cuisine => (
                    <button
                      key={cuisine}
                      onClick={() => setSelectedCuisine(cuisine)}
                      className={cn(
                        "px-5 py-2 rounded-full text-sm font-bold transition-all whitespace-nowrap",
                        selectedCuisine === cuisine 
                          ? "bg-ios-blue text-white shadow-lg shadow-ios-blue/20" 
                          : "bg-white/40 text-ios-gray hover:bg-white/60"
                      )}
                    >
                      {cuisine}
                    </button>
                  ))}
                </div>
              )}
              {filteredRecipes.length === 0 ? (
                <div className="text-center py-20 px-4">
                  {activeTab === 'history' ? <History className="mx-auto text-[#C6C6C8] mb-4" size={48} /> : <ChefHat className="mx-auto text-[#C6C6C8] mb-4" size={48} />}
                  <p className="text-[#8E8E93] text-lg">
                    {activeTab === 'favorites' && "No favorite recipes yet."}
                    {activeTab === 'history' && "You haven't cooked anything yet!"}
                    {activeTab === 'recipes' && "Ready for a culinary adventure?"}
                  </p>
                  <p className="text-sm text-[#8E8E93] mt-2">
                    {activeTab === 'favorites' && "Star recipes to see them here."}
                    {activeTab === 'history' && "Mark recipes as cooked to track your progress."}
                    {activeTab === 'recipes' && "Tap below to generate recipes!"}
                  </p>
                </div>
              ) : (
                <div className="grid grid-cols-1 gap-6">
                  {filteredRecipes.map((recipe) => (
                    <Card 
                      key={recipe.id} 
                      className="overflow-hidden active:scale-[0.98] transition-transform cursor-pointer !bg-white/40 group border border-white/20"
                      onClick={() => setActiveRecipe(recipe)}
                    >
                      <div className="p-6">
                        {activeTab === 'history' && (recipe as any).cookedAt && (
                          <div className="mb-4 flex items-center gap-2 text-[10px] font-black uppercase text-ios-gray bg-black/5 w-fit px-2.5 py-1 rounded-lg">
                            <Calendar size={12} />
                            Cooked on {new Date((recipe as any).cookedAt.seconds * 1000).toLocaleDateString(undefined, { month: 'short', day: 'numeric', year: 'numeric' })}
                          </div>
                        )}
                        <div className="flex justify-between items-start mb-4">
                          <div className="flex-1">
                            <div className="flex items-center gap-2 mb-2">
                              <span className="text-[10px] font-black uppercase tracking-widest text-ios-blue bg-ios-blue/10 px-2 py-0.5 rounded-md">
                                {recipe.cuisine}
                              </span>
                              <span className="text-[10px] font-[500] text-ios-gray italic">
                                {recipe.source}
                              </span>
                            </div>
                            <h3 className="text-2xl font-extrabold tracking-tight leading-tight mb-2 group-hover:text-ios-blue transition-colors">
                              {recipe.title}
                            </h3>
                          </div>
                          <div className="text-right">
                            <div className="bg-white/60 backdrop-blur-sm px-3 py-1.5 rounded-xl border border-white/40 shadow-sm">
                              <span className="text-lg font-black block leading-none">{recipe.prepTime}</span>
                              <span className="text-[10px] font-bold text-ios-gray uppercase tracking-tighter">Min</span>
                            </div>
                          </div>
                        </div>

                        <p className="text-[15px] text-ios-gray font-medium line-clamp-2 mb-6 leading-relaxed">
                          {recipe.description}
                        </p>

                        <div className="flex items-center justify-between">
                          <div className="flex gap-1.5">
                            {recipe.dietary.slice(0, 2).map((tag, idx) => (
                              <span key={idx} className="bg-black/5 text-black/60 text-[10px] font-bold px-2.5 py-1 rounded-lg">
                                {tag}
                              </span>
                            ))}
                          </div>
                          <div className="flex items-center gap-4">
                            <button 
                              onClick={(e) => { e.stopPropagation(); handleSaveFavorite(recipe); }}
                              className="p-2.5 bg-white/60 rounded-full shadow-sm hover:scale-110 active:scale-95 transition-all text-ios-gray hover:text-red-500"
                            >
                              <Heart className={cn("w-5 h-5", favorites.some(f => f.title === recipe.title) ? "fill-red-500 text-red-500" : "")} />
                            </button>
                            <div className="flex items-center gap-1.5 text-ios-blue font-black text-sm group-hover:translate-x-1 transition-transform">
                              <span>Details</span>
                              <ChevronRight size={16} />
                            </div>
                          </div>
                        </div>
                      </div>
                    </Card>
                  ))}
                </div>
              )}
            </motion.div>
          )}

          {activeTab === 'mealPlan' && (
            <motion.div 
              key="mealPlan"
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, y: -20 }}
              className="space-y-6 pb-20"
            >
              {mealPlan.length === 0 ? (
                <div className="text-center py-20 px-4">
                  <Calendar className="mx-auto text-[#C6C6C8] mb-4" size={48} />
                  <p className="text-[#8E8E93] text-lg font-bold">Planned for Perfection</p>
                  <p className="text-sm text-[#8E8E93] mt-2 mb-8">Generate a weekly roadmap based on your ingredients.</p>
                  <IOSButton 
                    className="w-full h-14 !rounded-2xl" 
                    onClick={handleGenerateMealPlan}
                    disabled={isGeneratingMealPlan}
                  >
                    {isGeneratingMealPlan ? <Loader2 className="animate-spin" /> : <Sparkles />}
                    {isGeneratingMealPlan ? "Planning Weeks..." : "Generate Meal Plan"}
                  </IOSButton>
                </div>
              ) : (
                <div className="space-y-4">
                  {mealPlan.map((day, idx) => (
                    <Card key={idx} className="p-6 bg-white/40 backdrop-blur-md">
                      <h3 className="text-xl font-black mb-4 text-ios-blue border-b border-black/5 pb-2">{day.day}</h3>
                      <div className="space-y-4">
                        {['breakfast', 'lunch', 'dinner'].map((meal) => (
                          <div key={meal} className="flex gap-4">
                            <span className="text-[10px] font-black uppercase text-ios-gray w-16 pt-1 tracking-widest">{meal}</span>
                            <div>
                              <p className="font-bold text-[17px] leading-tight mb-1">{(day as any)[meal].title}</p>
                              <p className="text-[14px] text-ios-gray font-medium">{(day as any)[meal].description}</p>
                            </div>
                          </div>
                        ))}
                      </div>
                    </Card>
                  ))}
                  <IOSButton variant="secondary" onClick={handleGenerateMealPlan} className="w-full">
                    Refresh Meal Plan
                  </IOSButton>
                </div>
              )}
            </motion.div>
          )}

          {activeTab === 'shopping' && (
            <motion.div 
              key="shopping"
              initial={{ opacity: 0, scale: 0.95 }}
              animate={{ opacity: 1, scale: 1 }}
              exit={{ opacity: 0, scale: 1.05 }}
              className="space-y-6 pb-20"
            >
              <div className="flex justify-between items-center px-1">
                <p className="text-[13px] font-semibold text-[#8E8E93] uppercase tracking-wider">{shoppingList.length} Items</p>
                <IOSButton 
                  variant="ghost" 
                  onClick={handleAISuggestions} 
                  disabled={isSuggestingGroceries}
                  className="!p-0 !h-auto flex items-center gap-2 text-ios-blue text-sm font-black"
                >
                  {isSuggestingGroceries ? <Loader2 size={16} className="animate-spin" /> : <Sparkles size={16} />}
                  AI Suggestions
                </IOSButton>
              </div>

              <div className="bg-white rounded-[24px] overflow-hidden shadow-sm border border-[#C6C6C8]">
                 {shoppingList.length === 0 ? (
                  <div className="p-12 text-center text-[#8E8E93]">
                    Your list is empty.
                  </div>
                 ) : (
                  <div className="divide-y divide-[#F2F2F7]">
                    {shoppingList.map((item) => (
                      <div 
                        key={item.id} 
                        className="flex items-center gap-4 p-4 active:bg-[#F2F2F7] transition-colors"
                        onClick={() => handleToggleShopping(item)}
                      >
                        <div className={cn("transition-colors", item.checked ? "text-[#007AFF]" : "text-[#C6C6C8]")}>
                          {item.checked ? <CheckCircle2 size={24} /> : <Circle size={24} />}
                        </div>
                        <div className="flex-1">
                          <span className={cn("text-[17px] font-medium", item.checked && "line-through text-[#8E8E93]")}>
                            {item.name}
                          </span>
                        </div>
                        <button 
                          onClick={(e) => { e.stopPropagation(); deleteDoc(doc(db, `users/${user.uid}/shoppingList`, item.id)); }}
                          className="text-[#FF3B30] p-1"
                        >
                          <Trash2 size={18} />
                        </button>
                      </div>
                    ))}
                  </div>
                 )}
              </div>
            </motion.div>
          )}
        </AnimatePresence>
      </main>

      {/* Navigation Tab Bar */}
      <div className="fixed bottom-6 left-6 right-6 glass-morphism !rounded-[24px] px-2 pt-2 pb-2 flex justify-between items-center z-50 shadow-2xl">
        {[
          { id: 'inventory', icon: Refrigerator, label: 'Kitchen' },
          { id: 'recipes', icon: ChefHat, label: 'Recipes' },
          { id: 'mealPlan', icon: Calendar, label: 'Meals' },
          { id: 'history', icon: History, label: 'History' },
          { id: 'favorites', icon: Heart, label: 'Favorites' },
          { id: 'shopping', icon: ShoppingCart, label: 'Shopping' },
        ].map((tab) => (
          <button
            key={tab.id}
            onClick={() => setActiveTab(tab.id)}
            className="flex-1 flex flex-col items-center gap-1.5 py-2 relative"
          >
            <tab.icon className={cn("w-6 h-6 transition-all duration-300", activeTab === tab.id ? "text-ios-blue scale-110" : "text-ios-gray")} />
            <span className={cn("text-[10px] font-bold tracking-tight", activeTab === tab.id ? "text-ios-blue" : "text-ios-gray")}>
              {tab.label}
            </span>
            {activeTab === tab.id && (
              <motion.div layoutId="activeTab" className="absolute -bottom-1 w-8 h-1 bg-ios-blue rounded-full shadow-[0_0_8px_rgba(0,122,255,0.5)]" />
            )}
          </button>
        ))}
      </div>

      {/* Modals & Overlays */}
      <AnimatePresence>
        {isAddingIngredient && (
          <motion.div 
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
            className="fixed inset-0 z-[60] flex items-end sm:items-center justify-center p-0 sm:p-4 bg-black/40 backdrop-blur-sm"
          >
            <motion.div 
              initial={{ y: "100%" }}
              animate={{ y: 0 }}
              exit={{ y: "100%" }}
              transition={{ type: "spring", damping: 25, stiffness: 200 }}
              className="w-full max-w-lg glass-morphism rounded-t-[40px] sm:rounded-[40px] p-8 shadow-2xl relative"
            >
              <button 
                onClick={() => setIsAddingIngredient(false)}
                className="absolute top-6 right-6 p-2 bg-[#F2F2F7] rounded-full text-[#8E8E93]"
              >
                <X size={20} />
              </button>
              <h2 className="text-2xl font-bold mb-8">Add Ingredient</h2>
              <div className="space-y-6">
                <div className="relative">
                  <label className="text-[13px] font-semibold text-[#8E8E93] uppercase ml-1 mb-2 block flex justify-between items-center">
                    Name
                    <button 
                      onClick={handleAutoCategorize}
                      disabled={isAutoCategorizing || !newIngredient.name}
                      className="text-ios-blue text-[11px] font-black uppercase tracking-widest flex items-center gap-1 disabled:opacity-50"
                    >
                      {isAutoCategorizing ? <Loader2 size={12} className="animate-spin" /> : <Sparkles size={12} />}
                      Magic Suggest
                    </button>
                  </label>
                  <IOSInput 
                    placeholder="e.g. Tomato, Milk, Chicken" 
                    value={newIngredient.name}
                    onChange={(e) => handleNameChange(e.target.value)}
                  />
                  {nameSuggestions.length > 0 && (
                    <div className="absolute top-full left-0 right-0 z-50 mt-2 bg-white/90 backdrop-blur-xl border border-white/40 rounded-2xl shadow-xl overflow-hidden animate-in fade-in slide-in-from-top-2">
                      {nameSuggestions.slice(0, 5).map(suggest => (
                        <button 
                          key={suggest}
                          onClick={() => {
                            setNewIngredient({...newIngredient, name: suggest});
                            setNameSuggestions([]);
                          }}
                          className="w-full text-left px-5 py-3.5 text-[15px] font-medium hover:bg-ios-blue/10 transition-colors border-b border-black/5 last:border-0"
                        >
                          {suggest}
                        </button>
                      ))}
                    </div>
                  )}
                </div>
                <div className="grid grid-cols-2 gap-4">
                  <div>
                    <label className="text-[13px] font-semibold text-[#8E8E93] uppercase ml-1 mb-2 block">Amount</label>
                    <IOSInput 
                      placeholder="e.g. 500" 
                      type="number"
                      value={newIngredient.amount}
                      onChange={(e) => setNewIngredient({...newIngredient, amount: e.target.value})}
                    />
                  </div>
                  <div className="relative">
                    <label className="text-[13px] font-semibold text-[#8E8E93] uppercase ml-1 mb-2 block">Unit</label>
                    <button 
                      onClick={() => setShowUnitDropdown(!showUnitDropdown)}
                      className="w-full bg-black/5 border border-white/20 rounded-2xl px-5 py-3.5 text-[16px] font-medium flex justify-between items-center backdrop-blur-sm"
                    >
                      {newIngredient.unit}
                      <ChevronRight size={16} className={cn("transition-transform", showUnitDropdown ? "rotate-90" : "")} />
                    </button>
                    {showUnitDropdown && (
                      <div className="absolute top-full left-0 right-0 z-50 mt-2 bg-white/90 backdrop-blur-xl border border-white/40 rounded-2xl shadow-xl overflow-hidden max-h-48 overflow-y-auto animate-in fade-in slide-in-from-top-2">
                        {UNIT_OPTIONS.map(unit => (
                          <button 
                            key={unit}
                            onClick={() => {
                              setNewIngredient({...newIngredient, unit: unit});
                              setShowUnitDropdown(false);
                            }}
                            className="w-full text-left px-5 py-3.5 text-[15px] font-medium hover:bg-ios-blue/10 transition-colors border-b border-black/5 last:border-0"
                          >
                            {unit}
                          </button>
                        ))}
                      </div>
                    )}
                  </div>
                </div>
                <div>
                  <label className="text-[13px] font-semibold text-[#8E8E93] uppercase ml-1 mb-2 block">Category & Icon</label>
                  <div className="flex gap-2 mb-4">
                    <input 
                      type="text"
                      placeholder="Icon (e.g. 🍎)"
                      className="w-16 bg-black/5 border border-white/20 rounded-2xl px-3 py-3.5 text-center text-xl"
                      value={newIngredient.icon}
                      onChange={(e) => setNewIngredient({...newIngredient, icon: e.target.value})}
                    />
                    <IOSInput 
                      placeholder="Custom Category..." 
                      value={newIngredient.category}
                      onChange={(e) => setNewIngredient({...newIngredient, category: e.target.value})}
                    />
                  </div>
                  <div className="flex flex-wrap gap-2">
                    {[
                      {name: 'Produce', icon: '🥬'}, 
                      {name: 'Meat', icon: '🥩'}, 
                      {name: 'Dairy', icon: '🥛'}, 
                      {name: 'Pantry', icon: '🥫'}, 
                      {name: 'Frozen', icon: '❄️'}
                    ].map(cat => (
                      <button
                        key={cat.name}
                        onClick={() => setNewIngredient({...newIngredient, category: cat.name, icon: cat.icon})}
                        className={cn(
                          "px-4 py-2 rounded-full text-sm font-semibold transition-all",
                          newIngredient.category === cat.name 
                            ? "bg-ios-blue text-white shadow-lg shadow-ios-blue/30" 
                            : "bg-black/5 text-ios-gray hover:bg-black/10"
                        )}
                      >
                        {cat.icon} {cat.name}
                      </button>
                    ))}
                  </div>
                </div>
                <IOSButton className="w-full py-4 !rounded-2xl mt-4" onClick={handleAddIngredient}>
                  Add to Kitchen
                </IOSButton>
              </div>
              <div className="h-safe-area mt-4" />
            </motion.div>
          </motion.div>
        )}

        {activeRecipe && (
          <motion.div 
            initial={{ x: "100%" }}
            animate={{ x: 0 }}
            exit={{ x: "100%" }}
            transition={{ type: "spring", damping: 30, stiffness: 300 }}
            className="fixed inset-0 z-[70] bg-white flex flex-col overflow-y-auto"
          >
            <div className="p-8 pt-16 glass-morphism !border-0 min-h-full">
              <button 
                onClick={() => setActiveRecipe(null)} 
                className="fixed top-8 left-6 p-3 bg-black/5 backdrop-blur-md rounded-full text-ios-blue z-[80] transition-all active:scale-90"
              >
                <ChevronRight size={24} className="rotate-180" />
              </button>

              <div className="max-w-3xl mx-auto w-full">
                <div className="flex flex-col gap-1 mb-8">
                  <span className="text-ios-blue font-black uppercase text-[11px] tracking-widest bg-ios-blue/10 w-fit px-3 py-1 rounded-full">
                    {activeRecipe.cuisine}
                  </span>
                  <span className="text-[13px] text-ios-gray font-medium italic mt-1 flex items-center gap-1">
                    {activeRecipe.source}
                    <a href={activeRecipe.sourceUrl} target="_blank" rel="noopener noreferrer" className="text-ios-blue hover:underline flex items-center gap-1 ml-2">
                      <ExternalLink size={12} />
                      Learn More
                    </a>
                  </span>
                </div>

                <div className="flex justify-between items-start mb-8">
                  <h2 className="text-[44px] font-[900] leading-[1.1] tracking-tight">{activeRecipe.title}</h2>
                  <div className="bg-ios-blue shadow-[0_4px_24px_rgba(0,122,255,0.3)] p-4 rounded-3xl text-center min-w-[90px]">
                    <p className="text-3xl font-black text-white leading-none">{activeRecipe.prepTime}</p>
                    <p className="text-[10px] text-white/70 font-black uppercase mt-1 tracking-widest">Min</p>
                  </div>
                </div>
                
                <p className="text-xl text-[#3A3A3C] font-medium leading-[1.6] mb-12 py-6 border-y border-black/5">{activeRecipe.description}</p>
                
                <div className="space-y-16">
                <section>
                  <h3 className="text-xl font-black mb-6 flex items-center gap-2">
                    <span className="w-1.5 h-6 bg-ios-blue rounded-full shadow-[0_0_8px_rgba(0,122,255,0.4)]" />
                    Ingredients
                  </h3>
                  <div className="space-y-3">
                    {activeRecipe.ingredients.map((ing, idx) => (
                      <div key={idx} className="flex items-center justify-between py-4 border-b border-black/5 last:border-0">
                        <div className="flex flex-col">
                          <span className="text-[17px] font-bold text-gray-800">{ing.name}</span>
                          <span className="text-xs font-bold text-ios-gray uppercase tracking-wider">{ing.amount} {ing.unit}</span>
                        </div>
                        <button 
                          onClick={() => handleAddToShopping(`${ing.amount} ${ing.unit} ${ing.name}`)}
                          className="p-2 bg-ios-blue/10 rounded-full text-ios-blue hover:bg-ios-blue/20 transition-all"
                        >
                          <Plus size={18} />
                        </button>
                      </div>
                    ))}
                  </div>
                </section>

                <section>
                  <h3 className="text-xl font-black mb-6 flex items-center gap-2">
                    <span className="w-1.5 h-6 bg-ios-blue rounded-full shadow-[0_0_8px_rgba(0,122,255,0.4)]" />
                    Instructions
                  </h3>
                  <div className="space-y-8">
                    {activeRecipe.instructions.map((step, idx) => (
                      <div key={idx} className="flex gap-5">
                        <span className="text-3xl font-black text-ios-blue/15 tabular-nums">{(idx + 1).toString().padStart(2, '0')}</span>
                        <p className="text-[17px] leading-[1.6] pt-1 text-gray-700 font-medium">{step}</p>
                      </div>
                    ))}
                  </div>
                </section>

                <div className="py-12">
                  <IOSButton 
                    onClick={() => handleICookedThis(activeRecipe)}
                    className="w-full h-16 !rounded-[24px] text-xl font-bold shadow-2xl flex items-center justify-center gap-3"
                  >
                    <History size={24} />
                    I Cooked This
                  </IOSButton>
                  <p className="text-center text-ios-gray text-xs mt-4 font-medium italic">
                    This will automatically adjust your kitchen inventory.
                  </p>
                </div>
              </div>
            </div>
          </div>
            <div className="pb-20" />
          </motion.div>
        )}
      </AnimatePresence>
    </div>
  );
}

function getCategoryIcon(cat: string) {
  switch (cat) {
    case 'Produce': return '🥬';
    case 'Meat': return '🥩';
    case 'Dairy': return '🥛';
    case 'Pantry': return '🥫';
    case 'Frozen': return '❄️';
    default: return '📦';
  }
}
