import { useState, useCallback } from 'react';
import { INVENTORY_CONFIG, SERVICE_ADDRESS } from '../config/InventoryConfig';
import { GetToken } from '../pages/TokenVerifier';
import { useAuth } from "../contexts/authProvider";


const useInventory = () => {

  // Creates initial inventory structure
	const [inventories, setInventories] = useState(
		Object.fromEntries(
			Object.entries(INVENTORY_CONFIG).map(([key, config]) => [
				key.toLowerCase(),
				config.data
			])
			)
		);

	const [enlargedItem, setEnlargedItem] = useState(null);
	const [errorMessage, setErrorMessage] = useState("");
	const [loading, setLoading] = useState(false);
	const {user, token, isAuthenticated} = useAuth();
	//Fetch Inventory Data Function
	const fetchInventoryData = useCallback(async (collection) => {
		setLoading(true);
		try {
			const response = await fetch(`/api/inventories/cards?type=${collection}`, {
                method: 'GET', headers: {"Authorization": `Bearer ${token}`}
			});
			console.log(response)
			if (response.ok) {
    const data = await response.json(); 

    const quantityMap = {};
    data.forEach(entry => {
        quantityMap[entry.cardName] = entry.quantity;
    });
    const configData = INVENTORY_CONFIG[collection].data;
    const updatedInventory = configData.map((item) => {
        const quantityFromJson = quantityMap[item.id2];

        return {
            ...item,
            quantity: quantityFromJson !== undefined ? quantityFromJson : item.quantity,
            locked: quantityFromJson > 0 ? false : item.locked
        };
    });

    setInventories(prev => ({
        ...prev,
        [collection.toLowerCase()]: updatedInventory
    }));
	}
			} catch (error) {
				console.error(`Error fetching ${collection} inventory:`, error);
			} finally {
				setLoading(false);
			}
		}, []);

	const handleSell = useCallback(async (item) => {
		if (item.quantity === 1) {
			setErrorMessage("You can't sell the last card!");
			return;
		}

		try {
			const response = await fetch(`/api/inventories/cards/sell?cardname=${item.id2}`, {
                method: 'POST', headers: {"Authorization": `Bearer ${token}`}
			});

			if (response.ok) {

				//Finds which collection contains sold item
				const inventoryKey = Object.keys(inventories).find(key => 
					inventories[key].some(inventoryItem => inventoryItem.id2 === item.id2)
				);

				if (inventoryKey) {
					setInventories(prev => ({
					...prev, // Keeps all other inventory collections unchanged
					[inventoryKey]: prev[inventoryKey].map(inventoryItem => //Updates only the specific collection
						inventoryItem.id2 === item.id2 
						? { ...inventoryItem, quantity: inventoryItem.quantity - 1 }
						: inventoryItem
						)
					}));

					setEnlargedItem(prev => {
						if (!prev || prev.id2 !== item.id2) return prev;
						return { ...prev, quantity: prev.quantity - 1 };
					});
					setErrorMessage("");
				}
			} else {
				alert(response.status);
			}
		} catch (error) {
			alert(error);
			}
	}, [inventories]);

    return {
        inventories,        // All inventory data
		enlargedItem,       // Currently selected card
		setEnlargedItem,    // Function to select a card
		errorMessage,       // Current error message
		setErrorMessage,    // Function to set errors
		loading,            // Loading state
		fetchInventoryData, // Function to fetch from server
		handleSell,         // Function to sell cards
    };
};

export default useInventory;