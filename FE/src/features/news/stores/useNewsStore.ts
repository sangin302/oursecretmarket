// src/features/news/stores/useNewsStore.ts
import { create } from 'zustand';
import { persist, createJSONStorage } from 'zustand/middleware';

type NewsStoreState = {
  favoriteIds: number[];
  addFavorite: (id: number) => void;
  removeFavorite: (id: number) => void;
  clearFavorites: () => void;
  isFavorite: (id: number) => boolean;
};

export const useNewsStore = create<NewsStoreState>()(
  persist(
    (set, get) => ({
      favoriteIds: [],
      addFavorite: (id: number) =>
        set((state) => {
          if (state.favoriteIds.includes(id)) return state;
          const newFavorites = [id, ...state.favoriteIds].slice(0, 5); // 최대 5개
          return { favoriteIds: newFavorites };
        }),
      removeFavorite: (id: number) =>
        set((state) => ({
          favoriteIds: state.favoriteIds.filter((fId) => fId !== id),
        })),
      clearFavorites: () => set({ favoriteIds: [] }),
      isFavorite: (id: number) => get().favoriteIds.includes(id),
    }),
    {
      name: 'news-store',
      version: 2,
      storage: createJSONStorage(() => localStorage),
      partialize: (s) => ({ favoriteIds: s.favoriteIds }),
    },
  ),
);
