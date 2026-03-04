import React, { useLayoutEffect, useRef, useState } from "react";
import { useNavigate } from "react-router-dom";
import './PackShowcase.css';
import packImage from '../images/Karttech_mystery.png';
import Basketball from '../images/basketball_players/pack/Tal Tech Basketball card pack pilt 1.png';
import Teachers from '../images/teachers/pack/TalTech Teachers Pack pilt.png';
import Christmas from '../images/christmas/pack/Taltech Christmas pack.png';
import Taltech from '../images/taltech/pack/Tal Tech card pack.png';
import { GetToken, VerifyToken, GetCode } from "./TokenVerifier";
import { useCollection } from './CollectionContext';
import { useAuth } from "../contexts/authProvider";



const PackShowcase = () => {
    const inventoryTeachersData = [
        { id: 1, id2: "Teachers-C-AgoLuberg", name: 'Luberg', fullname: 'Ago Luberg', image: require('../images/teachers/Ago_Luberg_common.png'), rarity: 'common', quantity: 0, locked: true },
        { id: 3, id2: "Teachers-C-MohammadTariqMeeran", name: 'Meeran', fullname: 'Mohammad Tariq Meeran', image: require('../images/teachers/Mohammad_common.png'), rarity: 'common', quantity: 0, locked: true },
        { id: 2, id2: "Teachers-C-JaanPenjam", name: 'Penjam', fullname: 'Jaan Penjam', image: require('../images/teachers/Jaan_Penjam_common.png'), rarity: 'common', quantity: 0, locked: true },
        { id: 4, id2: "Teachers-C-TanelTammet", name: 'Tammet', fullname: 'Tanel Tammet', image: require('../images/teachers/Tanel_Tammet_common.png'), rarity: 'common', quantity: 0, locked: true },
        { id: 5, id2: "Teachers-U-AgoLuberg", name: 'Luberg', fullname: 'Ago Luberg', image: require('../images/teachers/Ago_Luberg_uncommon.png'), rarity: 'uncommon', quantity: 0, locked: true },
        { id: 8, id2: "Teachers-U-MohammadTariqMeeran", name: 'Meeran', fullname: 'Mohammad Tariq Meeran', image: require('../images/teachers/Mohammad_uncommon.png'), rarity: 'uncommon', quantity: 0, locked: true },
        { id: 7, id2: "Teachers-U-JaanPenjam", name: 'Penjam', fullname: 'Jaan Penjam', image: require('../images/teachers/Jaan_Penjam_uncommon.png'), rarity: 'uncommon', quantity: 0, locked: true },
        { id: 6, id2: "Teachers-U-TanelTammet", name: 'Tammet', fullname: 'Tanel Tammet', image: require('../images/teachers/Tanel_Tammet_uncommon.png'), rarity: 'uncommon', quantity: 0, locked: true },
        { id: 9, id2: "Teachers-R-AgoLuberg", name: 'Luberg', fullname: 'Ago Luberg', image: require('../images/teachers/Ago_Luberg_rare.png'), rarity: 'rare', quantity: 0, locked: true },
        { id: 12, id2: "Teachers-R-MohammadTariqMeeran", name: 'Meeran', fullname: 'Mohammad Tariq Meeran', image: require('../images/teachers/Mohammad_rare.png'), rarity: 'rare', quantity: 0, locked: true },
        { id: 11, id2: "Teachers-R-JaanPenjam", name: 'Penjam', fullname: 'Jaan Penjam', image: require('../images/teachers/Jaan_Penjam_rare.png'), rarity: 'rare', quantity: 0, locked: true },
        { id: 10, id2: "Teachers-R-TanelTammet", name: 'Tammet', fullname: 'Tanel Tammet', image: require('../images/teachers/Tanel_Tammet_rare.png'), rarity: 'rare', quantity: 0, locked: true },
        { id: 13, id2: "Teachers-E-AgoLuberg", name: 'Luberg', fullname: 'Ago Luberg', image: require('../images/teachers/Ago_Luberg_epic.png'), video: require('../images/teachers/Ago_Luberg_epic.mp4'), rarity: 'epic', quantity: 0, locked: true },
        { id: 16, id2: "Teachers-E-MohammadTariqMeeran", name: 'Meeran', fullname: 'Mohammad Tariq Meeran', image: require('../images/teachers/Mohammad_epic.png'), video: require('../images/teachers/Mohammad_epic.mp4'), rarity: 'epic', quantity: 0, locked: true },
        { id: 15, id2: "Teachers-E-JaanPenjam", name: 'Penjam', fullname: 'Jaan Penjam', image: require('../images/teachers/Jaan_Penjam_epic.png'), video: require('../images/teachers/Jaan_Penjam_epic.mp4'), rarity: 'epic', quantity: 0, locked: true },
        { id: 14, id2: "Teachers-E-TanelTammet", name: 'Tammet', fullname: 'Tanel Tammet', image: require('../images/teachers/Tanel_Tammet_epic.png'), video: require('../images/teachers/Tanel_Tammet_epic.mp4'), rarity: 'epic', quantity: 0, locked: true },
        { id: 17, id2: "Teachers-L-AgoLuberg", name: 'Luberg', fullname: 'Ago Luberg', image: require('../images/teachers/Ago_Luberg_legendary.png'), rarity: 'legendary', quantity: 0, locked: true },
        { id: 20, id2: "Teachers-L-MohammadTariqMeeran", name: 'Meeran', fullname: 'Mohammad Tariq Meeran', image: require('../images/teachers/Mohammad_legendary.png'), rarity: 'legendary', quantity: 0, locked: true },
        { id: 19, id2: "Teachers-L-JaanPenjam", name: 'Penjam', fullname: 'Jaan Penjam', image: require('../images/teachers/Jaan_Penjam_legendary.png'), rarity: 'legendary', quantity: 0, locked: true },
        { id: 18, id2: "Teachers-L-TanelTammet", name: 'Tammet', fullname: 'Tanel Tammet', image: require('../images/teachers/Tanel_Tammet_legendary.png'), rarity: 'legendary', quantity: 0, locked: true },
        ];
    const inventoryBasketballData = [
        { id: 1, id2: "Basketball-C-Arop",name: 'Arop', fullname: 'Birk Birger Arop', image: require('../images/basketball_players/Birk_Birger_Arop_pilt.png'), video: require('../images/basketball_players/Birk_Birger_Arop_video.mp4'), rarity: 'common', quantity: 0, locked: true },
        { id: 2, id2: "Basketball-C-Pehka",name: 'Pehka', fullname: 'Ran Andre Pehka', image: require('../images/basketball_players/Ran_Andre_Pehka_pilt.png'), video: require('../images/basketball_players/Ran_Andre_Pehka_video.mp4'), rarity: 'common', quantity: 0, locked: true },
        { id: 3, id2: "Basketball-C-Tassa",name: 'Tassa', fullname: 'Aleksander Tassa', image: require('../images/basketball_players/Aleksander_Tassa_pilt.png'), video: require('../images/basketball_players/Aleksander_Tassa_video.mp4'), rarity: 'common', quantity: 0, locked: true },
        { id: 4, id2: "Basketball-U-Jurkatamm",name: 'Jurkatamm', fullname: 'Taavi Jurkatamm', image: require('../images/basketball_players/Taavi_Jurkatamm_uncommon_pilt.png'), video: require('../images/basketball_players/Taavi_Jurkatamm_uncommon_video.mp4'), rarity: 'uncommon', quantity: 0, locked: true },
        { id: 5, id2: "Basketball-U-Killing",name: 'Killing', fullname: 'Kris Killing', image: require('../images/basketball_players/Kris_Killing_uncommon_pilt.png'), video: require('../images/basketball_players/Kris_Killing_uncommon_video.mp4'), rarity: 'uncommon', quantity: 0, locked: true },
        { id: 6, id2: "Basketball-U-Valb",name: 'Välb', fullname: 'Kaarel Välb', image: require('../images/basketball_players/Kaarel_Välb_uncommon_pilt.png'), video: require('../images/basketball_players/Kaarel_Välb_uncommon_video.mp4'), rarity: 'uncommon', quantity: 0, locked: true },
        { id: 7, id2: "Basketball-R-Andre",name: 'Andre', fullname: 'Rasmus Andre', image: require('../images/basketball_players/Rasmus_Andre_rare_pilt.png'), video: require('../images/basketball_players/Rasmus_Andre_rare_video.mp4'), rarity: 'rare', quantity: 0, locked: true },
        { id: 8, id2: "Basketball-R-Jurgens",name: 'Jürgens', fullname: 'Carlos Jürgens', image: require('../images/basketball_players/Carlos_Jürgens_rare_pilt.png'), video: require('../images/basketball_players/Carlos_Jürgens_rare_video.mp4'), rarity: 'rare', quantity: 0, locked: true },
        { id: 9, id2: "Basketball-R-Varrak",name: 'Varrak', fullname: 'Alar Varrak', image: require('../images/basketball_players/Alar_Varrak_rare_pilt.png'), video: require('../images/basketball_players/Alar_Varrak_rare_video.mp4'), rarity: 'rare', quantity: 0, locked: true },        
        { id: 10, id2: "Basketball-E-Kitsing",name: 'Kitsing', fullname: 'Kristjan Kitsing', image: require('../images/basketball_players/Kristjan_Kitsing_epic_pilt.png'), video: require('../images/basketball_players/Kristjan_Kitsing_epic_video.mp4'), rarity: 'epic', quantity: 0, locked: true },
        { id: 11, id2: "Basketball-E-Post",name: 'Post', fullname: 'Siim-Markus Post', image: require('../images/basketball_players/Siim_Markus_Post_epic_pilt.png'), video: require('../images/basketball_players/Siim_Markus_Post_epic_video.mp4'), rarity: 'epic', quantity: 0, locked: true },
        { id: 12, id2: "Basketball-L-Metsalu",name: 'Metsalu', fullname: 'Oliver Metsalu', image: require('../images/basketball_players/Oliver_Metsalu_legendary_pilt.png'), video: require('../images/basketball_players/Oliver_Metsalu_legendary_video.mp4'), rarity: 'legendary', quantity: 0, locked: true },
        
    ];
    const inventoryChristmasData = [
        { id: 1, id2: "Christmas-C-Taltech", name: 'Taltech', fullname: 'Taltech - Christmas', image: require('../images/christmas/Christmas_TalTech_common.png'), rarity: 'common', quantity: 2, locked: false },
        { id: 2, id2: "Christmas-C-Spordiklubi", name: 'Sport', fullname: 'Spordiklubi - Christmas', image: require('../images/christmas/Christmas_TalTech_Spordiklubi_common.png'), rarity: 'common', quantity: 2, locked: false },
        { id: 3, id2: "Christmas-U-Tipikas", name: 'Juulius', fullname: 'Juulius Tipikas - Christmas', image: require('../images/christmas/Christmas_Juulius_Tipikas_uncommon.png'), rarity: 'uncommon', quantity: 2, locked: false },
        { id: 4, id2: "Christmas-U-Voll", name: 'Hendrik', fullname: 'Hendrik Voll - Christmas', image: require('../images/christmas/Hendrik_Voll_uncommon.png'), rarity: 'uncommon', quantity: 2, locked: false },
        { id: 5, id2: "Christmas-R-Kitsing", name: 'Kristjan', fullname: 'Kristjan Kitsing - Christmas', image: require('../images/christmas/Christmas_Kristjan_Kitsing_rare.png'), rarity: 'rare', quantity: 2, locked: false },
        { id: 6, id2: "Christmas-R-Tux", name: 'Tux', fullname: 'Killer Tux - Christmas', image: require('../images/christmas/Tux_killer.png'), rarity: 'rare', quantity: 2, locked: false },
        { id: 7, id2: "Christmas-E-Luberg", name: 'Ago', fullname: 'Ago Luberg - Christmas', image: require('../images/christmas/Ago_Luberg_Epic.png'), rarity: 'epic', quantity: 2, locked: false },
        { id: 8, id2: "Christmas-L-Land", name: 'Tiit', fullname: 'Tiit Land - Christmas', image: require('../images/christmas/Tiit_Land_legendary.png'), rarity: 'legendary', quantity: 2, locked: false },
        ];
    const inventoryTaltechData = [
        { id: 1, id2: "Taltech-C-Loodusteaduskond", name: 'Loodus', fullname: 'Loodusteaduskond - Taltech', image: require('../images/taltech/Loodusteaduskond_common.png'), rarity: 'common', quantity: 0, locked: true },
        { id: 2, id2: "Taltech-C-Majandusteaduskond", name: 'Majandus', fullname: 'Majandusteaduskond - Taltech', image: require('../images/taltech/Majandusteaduskond_common.png'), rarity: 'common', quantity: 0, locked: true },
        { id: 3, id2: "Taltech-U-Mereakadeemia", name: 'Meri', fullname: 'Mereakadeemia - Taltech', image: require('../images/taltech/Mereakadeemia_uncommon.png'), rarity: 'uncommon', quantity: 0, locked: true },
        { id: 4, id2: "Taltech-R-Inseneeriateaduskond", name: 'Inseneeria', fullname: 'Inseneeriateaduskond - Taltech', image: require('../images/taltech/Inseneeria_teaduskond_rare.png'), rarity: 'rare', quantity: 0, locked: true },
        { id: 5, id2: "Taltech-R-Taltech", name: 'Taltech', fullname: 'Taltechi logo - Taltech', image: require('../images/taltech/TalTech_logo_rare.png'), rarity: 'rare', quantity: 0, locked: true },
        { id: 6, id2: "Taltech-E-Tux", name: 'Tux', fullname: 'Tux - Taltech', image: require('../images/taltech/Tux_epic.png'), rarity: 'epic', quantity: 0, locked: true },
        { id: 7, id2: "Taltech-E-IT", name: 'IT', fullname: 'IT-teaduskond - Taltech', image: require('../images/taltech/It_teaduskond_epic.png'), rarity: 'epic', quantity: 0, locked: true },
        { id: 8, id2: "Taltech-L-Tipikas", name: 'Juulius', fullname: 'Juulius Tipikas - Taltech', image: require('../images/taltech/Juulius_Tipikas_legendary.png'), rarity: 'legendary', quantity: 0, locked: true },
        ];
const navigate = useNavigate()
    const packImageFinal = useRef(packImage)
    const [packImageChosen, setPackImageChosen] = useState(packImage)
    const cardsContainerRef = useRef(null);
    const [buttonText, setButtonText] = useState("Open Pack")
    const { collection } = useCollection("")
    const [cardImage1, setCardImage1] = useState("")
    const [cardImage2, setCardImage2] = useState("")
    const [cardImage3, setCardImage3] = useState("")
    const opened = useRef(false)
    const initialized = useRef(false)
    const {user, token, isAuthenticated} = useAuth();
    useLayoutEffect(() => {
        if (!initialized.current) {
            if (collection === 'Basketball'){
                setPackImageChosen(Basketball)
            } else if (collection === 'Teachers'){
                setPackImageChosen(Teachers)
            } else if (collection === 'Christmas'){
                setPackImageChosen(Christmas)
            } else if (collection === 'Taltech'){
                setPackImageChosen(Taltech)
            }
            initialized.current = true
            const check = async () => {
                if (await VerifyToken(GetToken()) === false) {
                    navigate("../login");
                }
            };
            check().then();
        }
    }, [navigate]);

    const handleButtonClick = () => {
        
        if (buttonText === "Open Pack") {
            setButtonText("Claim Cards");
            if (!opened.current) {
                openPack();
            }
        } else {
            navigate("/shop");
        }
        const code = GetCode();
        if (collection === "Basketball"){
            const get_card = async () => {
                if (opened.current) {
                    return
                }
                try {
                    const response = await fetch(`/api/packs/packs/open?type=${collection}`, {
                        method: 'POST', headers: {"Authorization": `Bearer ${token}`}
                    });
                    console.log(response)
                    if (!response.ok) {
                        alert(response.status);
                        return
                    }
                    const data = await response.json();
                    console.log(data)
                    opened.current = true
                    const card1image = data.outcome[0]
                    const card2image = data.outcome[1]
                    const card3image = data.outcome[2]
                    const basketball1 = inventoryBasketballData.find(item => item.id2 === card1image);
                    setCardImage1(basketball1.image)
                    const basketball2 = inventoryBasketballData.find(item => item.id2 === card2image);
                    setCardImage2(basketball2.image)
                    const basketball3 = inventoryBasketballData.find(item => item.id2 === card3image);
                    setCardImage3(basketball3.image)
                        
                } 
                catch (error) {
                    alert(error);
                }
            };
            get_card().then()
        }
        if (collection === "Christmas"){
            const get_card = async () => {
                if (opened.current) {
                    return
                }
                try {
                    const response = await fetch(`/api/packs/packs/open?type=${collection}`, {
                        method: 'POST', headers: {"Authorization": `Bearer ${token}`}
                    });
                    console.log(response)
                    if (!response.ok) {
                        alert(response.status);
                        return
                    }
                    const data = await response.json();
                    console.log(data)
                    opened.current = true
                    const card1image = data.outcome[0]
                    const card2image = data.outcome[1]
                    const card3image = data.outcome[2]
                    const christmas1 = inventoryChristmasData.find(item => item.id2 === card1image);
                    setCardImage1(christmas1.image)
                    const christmas2 = inventoryChristmasData.find(item => item.id2 === card2image);
                    setCardImage2(christmas2.image)
                    const christmas3 = inventoryChristmasData.find(item => item.id2 === card3image);
                    setCardImage3(christmas3.image)
                } 
                catch (error) {
                    alert(error);
                }
            };
            get_card().then()
        }
        if (collection === "Taltech"){
            const get_card = async () => {
                if (opened.current) {
                    return
                }
                try {
                    const response = await fetch(`/api/packs/packs/open?type=${collection}`, {
                        method: 'POST', headers: {"Authorization": `Bearer ${token}`}
                    });
                    console.log(response)
                    if (!response.ok) {
                        alert(response.status);
                        return
                    }
                    const data = await response.json();
                    console.log(data)
                    opened.current = true
                    const card1image = data.outcome[0]
                    const card2image = data.outcome[1]
                    const card3image = data.outcome[2]
                    const taltech1 = inventoryTaltechData.find(item => item.id2 === card1image);
                    setCardImage1(taltech1.image)
                    const taltech2 = inventoryTaltechData.find(item => item.id2 === card2image);
                    setCardImage2(taltech2.image)
                    const taltech3 = inventoryTaltechData.find(item => item.id2 === card3image);
                    setCardImage3(taltech3.image)
                } 
                catch (error) {
                    alert(error);
                }
            };
            get_card().then()
        }
        if (collection === "Teachers"){
            const get_card = async () => {
                if (opened.current) {
                    return
                }
                try {
                    const response = await fetch(`/api/packs/packs/open?type=${collection}`, {
                        method: 'POST', headers: {"Authorization": `Bearer ${token}`}
                    });
                    console.log(response)
                    if (!response.ok) {
                        alert(response.status);
                        return
                    }
                    const data = await response.json();
                    console.log(data)
                    opened.current = true
                    const card1image = data.outcome[0]
                    const card2image = data.outcome[1]
                    const card3image = data.outcome[2]
                    const teacher1 = inventoryTeachersData.find(item => item.id2 === card1image);
                    setCardImage1(teacher1.image)
                    const teacher2 = inventoryTeachersData.find(item => item.id2 === card2image);
                    setCardImage2(teacher2.image)
                    const teacher3 = inventoryTeachersData.find(item => item.id2 === card3image);
                    setCardImage3(teacher3.image)
                } 
                catch (error) {
                    alert(error);
                }
            };
            get_card().then()
        }
    };

    const openPack = () => {
        const packImageElement = packImageFinal.current;
        const cardsContainer = cardsContainerRef.current;
        if (packImageElement && cardsContainer) {
            packImageElement.classList.add('hide');
            cardsContainer.classList.add('show');
            const cards = cardsContainer.querySelectorAll('.card');
            cards.forEach((card, index) => {
                setTimeout(() => {
                    card.classList.add('reveal');
                }, index * 200); 
            });
        }
    };

    return (
        <div className="packshowcase-container">
            <div className="pack-and-cards-wrapper">
                <div className="pack-image-wrapper" ref={packImageFinal}>
                    <img
                        src={packImageChosen}
                        alt="Pack"
                        className="pack-image"
                        width="300"
                        height="400"
                        style={{ maxWidth: '80%', maxHeight: 'fit-content', marginTop: '20vh', marginBottom: '10vh' }}
                    />
                </div>
                {/* Cards Container */}
                <div className="cards-container" ref={cardsContainerRef}>
                    <div className="card">
                        <img src={cardImage1} alt="Card 1" className="card-image" />
                    </div>
                    <div className="card">
                        <img src={cardImage2} alt="Card 2" className="card-image" />
                    </div>
                    <div className="card">
                        <img src={cardImage3} alt="Card 3" className="card-image" />
                    </div>
                </div>
            </div>
            {/* Promo Button */}
            <div className="mt-40">
                <button className="promo-button" onClick={handleButtonClick}>
                    {buttonText}
                </button>
            </div>
        </div>
    );
};

export default PackShowcase;





