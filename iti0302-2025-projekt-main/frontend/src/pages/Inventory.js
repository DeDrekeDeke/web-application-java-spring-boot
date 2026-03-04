import {useLayoutEffect, useRef} from 'react';
import { useNavigate, NavLink } from 'react-router-dom';
import "bootstrap/dist/css/bootstrap.css";

import { INVENTORY_CONFIG } from '../config/InventoryConfig';
import { GetToken, VerifyToken } from './TokenVerifier';
import useInventory from '../hooks/useInventory';
import useDropdownState from '../hooks/useDropdownState';
import InventoryDropdown from '../components/InventoryDropdown';
import EnlargedItemModal from '../components/enlargedItem';
import './Inventory.css';


const Inventory = () => {
    const {
        inventories,
        enlargedItem,
        setEnlargedItem,
        errorMessage,
        setErrorMessage,
        loading,
        fetchInventoryData,
        handleSell,
    } = useInventory();

    const {
        dropdownStates,
        toggleDropdown,
        getOffsetBefore,
    } = useDropdownState();

    const navigate = useNavigate();
    const initialized = useRef(false)

    const closeEnlargedItem = () => {
        setEnlargedItem(null);
        setErrorMessage("");
    };

    useLayoutEffect(() => {
        if (!initialized.current) {
            initialized.current = true;
            const check = async () => {
                if (await VerifyToken(GetToken()) === false) {
                    // navigate("../login");
                }
            };
            check();

            // Fetch all inventory data
            Object.keys(INVENTORY_CONFIG).forEach(collection => {
                fetchInventoryData(collection);
            });
        }
    }, [navigate, fetchInventoryData]);

    //Loading state while data is being fetched
    if (loading) {
        return <div className="text-white text-center">Loading...</div>;
    }

    return (
		<>
		<div className="flex flex-col items-center space-y-4 text-white">
			{Object.keys(INVENTORY_CONFIG).map((collection, index) => ( //Iterates through array
				<div
					key={collection}
					className="mt-4 transform transition-transform duration-200"
					style={{ transform: `translateY(${getOffsetBefore(index)}vh)` }}
				>
					<InventoryDropdown
						collection={collection}
						index={index} //0, 1, 2 ,3
						config={INVENTORY_CONFIG[collection]} //Configuration for this collection
						isOpen={dropdownStates[`dropdown${index}`]}
						onToggle={() => toggleDropdown(index)}
						items={inventories[collection.toLowerCase()] || []} //Actual inventory items
						onItemClick={setEnlargedItem}
					/>
				</div>
			))}

			{/* Modal details */}
			{enlargedItem && (
				<EnlargedItemModal
					item={enlargedItem}
					onClose={closeEnlargedItem}
					onSell={handleSell}
					errorMessage={errorMessage}
				/>
			)}
		</div>
		</>
  );
};

export default Inventory;
