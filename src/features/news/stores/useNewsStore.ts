// src/features/news/stores/useNewsStore.ts
import { create } from 'zustand';
import { persist, createJSONStorage } from 'zustand/middleware';

type NewsStoreState = {
  favoriteIds: string[];
  addFavorite: (id: string) => void;
  removeFavorite: (id: string) => void;
  clearFavorites: () => void;
  isFavorite: (id: string) => boolean;
};

export const useNewsStore = create<NewsStoreState>()(
  persist(
    (set, get) => ({
      favoriteIds: [],
      addFavorite: (id: string) =>
        set((state) => {
          if (state.favoriteIds.includes(id)) return state;
          const newFavorites = [id, ...state.favoriteIds].slice(0, 5); // 최대 5개
          return { favoriteIds: newFavorites };
        }),
      removeFavorite: (id: string) =>
        set((state) => ({
          favoriteIds: state.favoriteIds.filter((fId) => fId !== id),
        })),
      clearFavorites: () => set({ favoriteIds: [] }),
      isFavorite: (id: string) => get().favoriteIds.includes(id),
    }),
    {
      name: 'news-store',
      version: 2,
      storage: createJSONStorage(() => localStorage),
      partialize: (s) => ({ favoriteIds: s.favoriteIds }),
    },
  ),
);
