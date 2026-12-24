import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import App from './App';

// Puts the screen into the empty div of index.html. You don't change this file.
createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <App />
  </StrictMode>,
);
