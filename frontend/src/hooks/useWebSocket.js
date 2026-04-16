import { useEffect, useRef, useCallback } from 'react';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

export function useWebSocket() {
  const clientRef = useRef(null);
  const subsRef = useRef([]);

  useEffect(() => {
    const client = new Client({
      webSocketFactory: () => new SockJS('/ws'),
      reconnectDelay: 5000,
      onConnect: () => {
        subsRef.current.forEach(({ topic, cb }) => client.subscribe(topic, m => cb(JSON.parse(m.body))));
      },
    });
    client.activate();
    clientRef.current = client;
    return () => client.deactivate();
  }, []);

  const subscribe = useCallback((topic, cb) => {
    subsRef.current.push({ topic, cb });
    if (clientRef.current?.connected) {
      clientRef.current.subscribe(topic, m => cb(JSON.parse(m.body)));
    }
  }, []);

  const send = useCallback((destination, body) => {
    if (clientRef.current?.connected) {
      clientRef.current.publish({ destination, body: JSON.stringify(body) });
    }
  }, []);

  return { subscribe, send };
}
