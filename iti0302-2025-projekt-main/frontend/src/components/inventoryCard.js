import React from 'react';
import { Button } from '@mui/material';
import { Lock } from 'lucide-react';
import { getRarityClasses, getHoverEffectClass } from '../utilities/rarityUtilities';

const InventoryCard = ({ item, onClick }) => {
    return (
        <Button
            variant="ghost"
            className={`p-2 h-auto aspect-auto hover:shadow-lg ${getHoverEffectClass(item.rarity)} relative card-glow card-glow-${item.rarity} ${item.locked ? 'cursor-not-allowed opacity-50' : ''}`} 
            onClick={(e) => {
                if (item.locked) {
                    e.preventDefault();
                    return;
                }
                e.stopPropagation();
                onClick(item);
            }}
            disabled={item.locked}
        >
            {/* LOCKED CARD */}
            <div className="flex flex-col items-center justify-center">
                {item.locked ? (
                <div className="relative">
                    <div className="absolute inset-0 bg-black bg-opacity-80 flex justify-center items-center">
                        <Lock className="text-white h-8 w-8" />
                    </div>
                    <img src={item.image} alt={item.name} className="w-[100px] h-[140px] object-cover opacity-30" />
                </div>
                ) : ( //UNLOCKED CARD
                <img src={item.image} alt={item.name} className="w-[100px] h-[140px] object-cover" />
                )}
                {/* ITEM NAME */}
                <span className={`text-xs mt-2 text-center ${getRarityClasses(item.rarity)}`}>
                    {item.name}
                </span>
            </div>
            {/* ITEM QUANTITY */}
            {item.quantity > 1 && (
            <span className="absolute bottom-6 bg-black text-white rounded-full text-xs w-6 h-6 flex items-center justify-center">
                {item.quantity}
            </span>
        )}
        </Button>
    );
};

export default InventoryCard;