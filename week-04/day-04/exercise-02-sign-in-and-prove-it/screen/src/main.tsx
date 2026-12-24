import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { AuthProvider } from 'react-oidc-context';
import App from './App';
import './styles.css';

// The address at which the browser opened this screen. It is not the same on every machine, so never write it here.
const here = window.location.origin;

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <AuthProvider
      authority={`${here}/sign-in`}
      // Yours: the name of this screen, and the address to come back to. The sign-in server's application.yml has both.
      client_id=""
      redirect_uri=""
      scope="openid profile"
      // Takes the used code out of the address, after the sign-in.
      onSigninCallback={() => window.history.replaceState({}, '', '/')}
    >
      <App />
    </AuthProvider>
  </StrictMode>,
);
