import { createContext, useContext, useEffect, useRef, useState, useCallback } from "react";
import SockJS from 'sockjs-client';
import { Client } from '@stomp/stompjs';
import { useAuth } from "./authProvider";
import { ContentCutOutlined } from "@mui/icons-material";

const SockContext = createContext();

const SockProvider = ({ children }) => {
    const clientRef = useRef(null);
    const [isConnected, setIsConnected] = useState(false);
    const subscriptionQueue = useRef([]);

    const connect = useCallback((token, updateBalance) => {
        if (clientRef.current && clientRef.current.active) return;
        const socket = new SockJS("/api/ws");
        const connectHeaders = token ? { Authorization: `Bearer ${token}` } : {};
        const stompClient = new Client({
            webSocketFactory: () => socket,
            reconnectDelay: 5000,
            connectHeaders: connectHeaders,
            onConnect: () => {
                setIsConnected(true);
                console.log("connected")

                if(token) {
                    stompClient.subscribe('/user/queue/balance', (msg) => {
                         if (msg.body) {
                             const payload = JSON.parse(msg.body);
                             updateBalance(payload["offset"], payload["isForCard"]);
                         }
                    });
                }
                subscriptionQueue.current.forEach(({ destination, callback, setUnsubscribe }) => {
                    const sub = stompClient.subscribe(destination, (msg) => {
                         if (msg.body) callback(JSON.parse(msg.body));
                    });
                    if(setUnsubscribe) setUnsubscribe(() => sub.unsubscribe());
                });

                subscriptionQueue.current = [];
            },
            onStompError: (frame) => {
                console.error('Broker reported error: ' + frame.headers['message']);
                console.error('Additional details: ' + frame.body);
            },
            onWebSocketClose: () => {
                setIsConnected(false);
            }
        });

        stompClient.activate();
        clientRef.current = stompClient;
    }, []);

    const subscribe = useCallback((destination, callback) => {
        if (clientRef.current && clientRef.current.connected) {
            const sub = clientRef.current.subscribe(destination, (msg) => {
                if (msg.body) callback(JSON.parse(msg.body));
            });
            return () => sub.unsubscribe();
        }

        else {
            let unsubscribeFn = null;

            const queueItem = {
                destination,
                callback,
                setUnsubscribe: (fn) => { unsubscribeFn = fn; }
            };

            subscriptionQueue.current.push(queueItem);

            return () => {
                if (unsubscribeFn) {
                    unsubscribeFn();
                } else {
                    subscriptionQueue.current = subscriptionQueue.current.filter(item => item !== queueItem);
                }
            };
        }
    }, []);

    useEffect(() => {
        return () => {
            if (clientRef.current) {
                clientRef.current.deactivate();
            }
        };
    }, []);

    return (
        <SockContext.Provider value={{ subscribe, connect, isConnected }}>
            {children}
        </SockContext.Provider>
    );
};

const useSock = () => useContext(SockContext);

export { SockProvider, useSock };