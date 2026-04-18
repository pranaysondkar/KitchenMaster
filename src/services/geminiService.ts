import { GoogleGenAI, Type } from "@google/genai";

const ai = new GoogleGenAI({ apiKey: process.env.GEMINI_API_KEY || "" });

export interface GeneratedRecipe {
  id: string;
  title: string;
  description: string;
  prepTime: number;
  ingredients: { name: string; amount: string; unit: string }[];
  instructions: string[];
  cuisine: string;
  dietary: string[];
  source: string;
  sourceUrl: string;
}

export interface MealPlanDay {
  day: string;
  breakfast: Partial<GeneratedRecipe>;
  lunch: Partial<GeneratedRecipe>;
  dinner: Partial<GeneratedRecipe>;
}

export async function generateRecipesFromIngredients(
  ingredients: string[], 
  preferredCuisine?: string
): Promise<GeneratedRecipe[]> {
  const cuisineContext = preferredCuisine ? `Specifically focus on ${preferredCuisine} cuisine.` : "";
  const prompt = `Based on the following ingredients found in my kitchen: ${ingredients.join(", ")}, generate 3 distinct and delicious recipes. ${cuisineContext}
  
  CRITICAL GUIDELINES:
  1. SMART USAGE: You do NOT need to use all ingredients. Choose the best combination.
  2. QUALITY OVER QUANTITY: Prioritize high-quality culinary logic.
  3. SOURCES: Provide a "source" (chef/heritage) and a fake but realistic "sourceUrl" (e.g., https://culinary-arts.com/recipes/pasta-pomodoro).
  4. STRUCTURED INGREDIENTS: Return ingredients as objects with {name, amount, unit}.
  
  For each recipe, provide a title, a short description, estimated prep time in minutes, a list of required ingredients, and step-by-step instructions.
  Categorize them by cuisine type and dietary restrictions.`;

  try {
    const response = await ai.models.generateContent({
      model: "gemini-3-flash-preview",
      contents: prompt,
      config: {
        responseMimeType: "application/json",
        responseSchema: {
          type: Type.ARRAY,
          items: {
            type: Type.OBJECT,
            properties: {
              id: { type: Type.STRING },
              title: { type: Type.STRING },
              description: { type: Type.STRING },
              prepTime: { type: Type.NUMBER },
              ingredients: { 
                type: Type.ARRAY, 
                items: { 
                  type: Type.OBJECT,
                  properties: {
                    name: { type: Type.STRING },
                    amount: { type: Type.STRING },
                    unit: { type: Type.STRING }
                  },
                  required: ["name", "amount", "unit"]
                }
              },
              instructions: { type: Type.ARRAY, items: { type: Type.STRING } },
              cuisine: { type: Type.STRING },
              dietary: { type: Type.ARRAY, items: { type: Type.STRING } },
              source: { type: Type.STRING },
              sourceUrl: { type: Type.STRING }
            },
            required: ["id", "title", "description", "prepTime", "ingredients", "instructions", "cuisine", "dietary", "source", "sourceUrl"]
          }
        }
      }
    });

    return JSON.parse(response.text || "[]");
  } catch (error) {
    console.error("Gemini Recipe Generation Error:", error);
    return [];
  }
}

export async function generateMealPlan(ingredients: string[]): Promise<MealPlanDay[]> {
  const prompt = `Based on these ingredients: ${ingredients.join(", ")}, create a 7-day weekly meal plan.
  For each day, provide a Breakfast, Lunch, and Dinner suggestion.
  Return an array of 7 objects, each with 'day' (e.g. Monday), 'breakfast', 'lunch', and 'dinner' objects.
  Each meal object should have 'title' and 'description'.`;

  try {
    const response = await ai.models.generateContent({
      model: "gemini-3-flash-preview",
      contents: prompt,
      config: {
        responseMimeType: "application/json",
        responseSchema: {
          type: Type.ARRAY,
          items: {
            type: Type.OBJECT,
            properties: {
              day: { type: Type.STRING },
              breakfast: { type: Type.OBJECT, properties: { title: { type: Type.STRING }, description: { type: Type.STRING } }, required: ["title", "description"] },
              lunch: { type: Type.OBJECT, properties: { title: { type: Type.STRING }, description: { type: Type.STRING } }, required: ["title", "description"] },
              dinner: { type: Type.OBJECT, properties: { title: { type: Type.STRING }, description: { type: Type.STRING } }, required: ["title", "description"] }
            },
            required: ["day", "breakfast", "lunch", "dinner"]
          }
        }
      }
    });
    return JSON.parse(response.text || "[]");
  } catch (error) {
    console.error("Meal Plan Error:", error);
    return [];
  }
}

export async function generateShoppingSuggestions(inventory: string[]): Promise<string[]> {
  const prompt = `My current kitchen inventory contains: ${inventory.join(", ")}.
  Suggest 10 items I should buy next to expand my cooking possibilities.
  Focus on versatile ingredients that complement what I already have.
  Return a simple array of strings (item names).`;

  try {
    const response = await ai.models.generateContent({
      model: "gemini-3-flash-preview",
      contents: prompt,
      config: {
        responseMimeType: "application/json",
        responseSchema: {
          type: Type.ARRAY,
          items: { type: Type.STRING }
        }
      }
    });
    return JSON.parse(response.text || "[]");
  } catch (error) {
    console.error("Shopping Suggestions Error:", error);
    return [];
  }
}

export async function categorizeIngredient(name: string): Promise<{ category: string; icon: string }> {
  const prompt = `Categorize the food ingredient "${name}" and suggest a single appropriate emoji icon for it. 
  Categories should be simple (e.g., Produce, Meat, Dairy, Pantry, Frozen, Bakery, Spice).
  Return a JSON object with 'category' and 'icon' (emoji string).`;

  try {
    const response = await ai.models.generateContent({
      model: "gemini-3-flash-preview",
      contents: prompt,
      config: {
        responseMimeType: "application/json",
        responseSchema: {
          type: Type.OBJECT,
          properties: {
            category: { type: Type.STRING },
            icon: { type: Type.STRING }
          },
          required: ["category", "icon"]
        }
      }
    });
    return JSON.parse(response.text || '{"category": "Other", "icon": "📦"}');
  } catch (error) {
    console.error("Categorization Error:", error);
    return { category: "Other", icon: "📦" };
  }
}
