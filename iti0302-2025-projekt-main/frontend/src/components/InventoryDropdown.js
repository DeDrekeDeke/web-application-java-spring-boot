import { Button, Card, CardContent } from '@mui/material';
import { ChevronDown } from 'lucide-react';
import InventoryCard from './inventoryCard';

const InventoryDropdown = ({ 
    collection, 
    index, 
    isOpen, 
    onToggle, 
    items, 
    onItemClick,
    config 
}) => {
    return (
        <div className="relative">
        <Button
            variant="outline"
            className="w-[200px]"
            onClick={onToggle}
            aria-expanded={isOpen}
            aria-haspopup="true"
        >
            {config.label} 
            <ChevronDown className={`ml-2 h-4 w-4 transition-transform ${isOpen ? 'rotate-180' : ''}`} /> {/*Small arrow rightside of config.label*/}
        </Button>

        {/* Dropdown content */}
        {isOpen && (
            <Card className="top-full items-center left-0 mt-2 w-[400px] z-10 border-4 border-fuchsia-950 bg-black">
                <CardContent className="p-2">
                    <div className="grid grid-cols-4 gap-3">
                    {items.filter(item => !item.image.endsWith('.mp4')).map((item) => ( //Excludes videos
                        <InventoryCard
                            key={item.id}
                            item={item}
                            onClick={onItemClick}
                        />
                    ))}
                    </div>
                </CardContent>
            </Card>
        )}
        </div>
    );
};

export default InventoryDropdown;