import { useState } from 'react';
import { INVENTORY_CONFIG } from '../config/InventoryConfig';

//Initial state setup
const useDropdownState = () => {
	const [dropdownStates, setDropdownStates] = useState(
		Object.fromEntries(
		Object.keys(INVENTORY_CONFIG).map((key, index) => [`dropdown${index}`, false])
		)
	);

	//Toggles states from previous
	const toggleDropdown = (index) => {
		const dropdownKey = `dropdown${index}`;
		setDropdownStates(prev => ({
		...prev,
		[dropdownKey]: !prev[dropdownKey]
		}));
	};

	//Calculates how much vertical offset should be applied, based on above opened dropdowns
	const getOffsetBefore = (index) => {
		const dropdownKeys = Object.keys(dropdownStates);
		return dropdownKeys.slice(0, index).reduce((sum, key) => 
			sum + (dropdownStates[key] ? 4 : 0), 0
		);
	};

	return {
		dropdownStates,
		toggleDropdown,
		getOffsetBefore,
	};
};

export default useDropdownState;