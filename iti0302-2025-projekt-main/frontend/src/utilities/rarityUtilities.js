import { RARITY_CONFIG } from '../config/InventoryConfig';

//Return text colors based on item rarity
export const getRarityClasses = (rarity) => {
  switch (rarity) {
    case 'common': return 'text-gray-500';
    case 'uncommon': return 'text-green-500';
    case 'rare': return 'text-blue-500';
    case 'epic': return 'text-fuchsia-500';
    case 'legendary': return 'text-yellow-600';
    default: return 'text-fuchsia-500';
  }
};

//Returns hex color values from configuration based on rarity
export const getRarityColor = (rarity) => {
  return RARITY_CONFIG[rarity]?.color ?? '#6B7280';
};

//Returns how much the item sells for
export const getSellValue = (rarity) => {
  return RARITY_CONFIG[rarity]?.sellValue ?? 0;
};

//Returns colors when hovering over items
export const getHoverEffectClass = (rarity) => {
  switch (rarity) {
    case 'common': return 'text-gray hover:shadow-gray-500';
    case 'uncommon': return 'hover:shadow-green-500';
    case 'rare': return 'hover:shadow-blue-500';
    case 'epic': return 'hover:shadow-fuchsia-500';
    case 'legendary': return 'hover:shadow-yellow-600';
    default: return 'hover:shadow-fuchsia-500';
  }
};