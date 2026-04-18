import React from 'react';
import { cn } from '../lib/utils';
import { motion } from 'motion/react';

interface CardProps extends React.ComponentPropsWithoutRef<'div'> {
  children: React.ReactNode;
}

export const Card = ({ children, className, ...props }: CardProps) => (
  <div 
    className={cn(
      "glass-morphism rounded-[24px] shadow-[0_8px_32px_rgba(0,0,0,0.05)] overflow-hidden",
      className
    )} 
    {...props}
  >
    {children}
  </div>
);

export const IOSButton = ({ 
  children, 
  variant = 'primary', 
  className, 
  ...props 
}: { 
  children: React.ReactNode; 
  variant?: 'primary' | 'secondary' | 'ghost' | 'danger';
} & React.ButtonHTMLAttributes<HTMLButtonElement>) => {
  const variants = {
    primary: "bg-ios-blue text-white shadow-[0_4px_12px_rgba(0,122,255,0.3)] hover:brightness-110",
    secondary: "bg-white/40 backdrop-blur-md text-ios-blue border border-white/20 hover:bg-white/60",
    ghost: "bg-transparent text-ios-blue hover:bg-white/20",
    danger: "bg-[#FF3B30] text-white shadow-[0_4px_12px_rgba(255,59,48,0.3)] hover:brightness-110"
  };

  return (
    <button 
      className={cn(
        "px-6 py-3 rounded-2xl font-bold transition-all flex items-center justify-center gap-2 active:scale-[0.97] disabled:opacity-50 disabled:pointer-events-none",
        variants[variant],
        className
      )}
      {...props}
    >
      {children}
    </button>
  );
};

export const IOSInput = (props: React.InputHTMLAttributes<HTMLInputElement>) => (
  <input 
    className="w-full bg-black/5 border border-white/20 rounded-2xl px-5 py-3.5 text-[16px] font-medium focus:ring-2 focus:ring-ios-blue/30 outline-none transition-all placeholder:text-gray-400 backdrop-blur-sm"
    {...props} 
  />
);

export const TabBar = ({ activeTab, onTabChange }: { activeTab: string, onTabChange: (tab: string) => void }) => {
  const tabs = [
    { id: 'inventory', icon: 'Refrigerator', label: 'Kitchen' },
    { id: 'recipes', icon: 'ChefHat', label: 'Recipes' },
    { id: 'favorites', icon: 'Heart', label: 'Favorites' },
    { id: 'shopping', icon: 'ShoppingCart', label: 'Shopping' },
  ];

  return (
    <div className="fixed bottom-0 left-0 right-0 bg-white/80 backdrop-blur-xl border-t border-[#C6C6C8] pb-safe-area flex justify-around items-center px-4 h-[84px] z-50">
      {tabs.map((tab) => (
        <button
          key={tab.id}
          onClick={() => onTabChange(tab.id)}
          className={cn(
            "flex flex-col items-center gap-1 group",
            activeTab === tab.id ? "text-[#007AFF]" : "text-[#8E8E93]"
          )}
        >
          <div className="relative">
            {/* Icons handled in App.tsx via Lucide component mapping for dynamic render if needed, or static here */}
            {/* But since we can't easily pass Lucide names, let's just use placeholder logic or pass components */}
            <span className="text-[10px] font-medium mt-1">{tab.label}</span>
          </div>
        </button>
      ))}
    </div>
  );
};
