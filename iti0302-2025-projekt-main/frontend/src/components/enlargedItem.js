import { Button, Card, CardContent } from '@mui/material';
import { getRarityClasses, getRarityColor, getSellValue } from '../utilities/rarityUtilities';

const EnlargedItemModal = ({ item, onClose, onSell, errorMessage }) => {
  return (
    <div className="fixed-overlay" onClick={onClose}>
        <Card 
            className="w-100vw max-h-[95vh] max-w-4/5 text-sm relative"
            //Creates different opacities with colors
            style={{
                '--rarity-color': getRarityColor(item.rarity),
                '--rarity-color-30': `${getRarityColor(item.rarity)}4D`,
                '--rarity-color-10': `${getRarityColor(item.rarity)}1A`,
                '--rarity-color-05': `${getRarityColor(item.rarity)}0D`,
            }}
            //onClick={(e) => e.stopPropagation()} //Prevents clicks inside the card from closing
        >

            {/* SELL BUTTON SECTION*/}
                <Button
                    variant="contained"
                    className={`px-3 py-2 rounded-md z-10 transition-colors ${
                        item.quantity <= 1 
                        ? '!bg-gray-400 !text-gray-800 !cursor-not-allowed !opacity-50' 
                        : '!bg-red-200 !text-red-600 hover:!bg-red-300'
                    }`}
                    onClick={(e) => {
                        if (item.quantity <= 1) return;
                        onSell(item);
                    }}
                    disabled={item.quantity <= 1}
                    >
                    {item.quantity <= 1 ? 'Cannot Sell (Last Item)' : `Sell for ${getSellValue(item.rarity)}`}
                </Button>
                <br/>
                <span className={`text-base font-semibold ${getRarityClasses(item.rarity)}`}>
                    {item.quantity > 1 && `${item.quantity}x`}
                </span>
                {errorMessage && (
                    <div className="text-red-600 mt-1 text-sm">{errorMessage}</div>
                    )}

            {/* MAIN CARD CONTENT */}
            <CardContent className="relative p-6 z-2 flex flex-col items-center justify-center p-0.5">
                {item.video && item.video.endsWith('.mp4') ? (
                <video
                    src={item.video}
                    className="mb-4 max-h-[50vh] max-w-full object-contain" //Ensures media maintains aspect ratio and fits container
                    loop
                    muted
                    autoPlay
                />
                ) : (
                <img
                    src={item.image}
                    alt={item.fullname}
                    className="mb-4 max-h-[50vh] max-w-full object-contain"
                />
                )}
                <span className={`text-xl font-semibold ${getRarityClasses(item.rarity)}`}>
                    {item.fullname}
                </span>
            </CardContent>

            {/* BACKGROUND ELEMENT */}
            <span className="opened-card-background" />
        </Card>
    </div>
  );
};

export default EnlargedItemModal;