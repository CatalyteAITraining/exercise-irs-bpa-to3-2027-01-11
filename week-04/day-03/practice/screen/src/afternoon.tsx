import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import OpenCases from './OpenCases';
import QuickCase from './QuickCase';
import './styles.css';

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <main>
      <h1>Case counter</h1>
      <OpenCases />
      <QuickCase />
    </main>
  </StrictMode>,
);
