import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import CallBack from './CallBack';
import './styles.css';

createRoot(document.getElementById('root')!).render(<StrictMode><CallBack /></StrictMode>);
