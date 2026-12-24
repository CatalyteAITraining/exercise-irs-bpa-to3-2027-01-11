import { useAuth } from 'react-oidc-context';
import CaseDesk from './CaseDesk';

export default function App() {
  const auth = useAuth();
  const signedIn = auth.user && !auth.user.expired ? auth.user : null;

  return (
    <main>
      <div className="top">
        <img src="/desk.svg" alt="" />
        <h1>Case desk</h1>
      </div>
      {auth.isLoading && <p role="status">Looking for your sign-in...</p>}
      {auth.error && <p role="alert">The sign-in failed: {auth.error.message}</p>}
      {!auth.isLoading && !signedIn && (
        <button type="button" onClick={() => auth.signinRedirect()}>Sign in</button>
      )}
      {signedIn && (
        <>
          <p>Signed in as {signedIn.profile.sub}</p>
          <button type="button" onClick={() => auth.removeUser()}>Sign out</button>
          <CaseDesk token={signedIn.access_token} />
        </>
      )}
    </main>
  );
}
