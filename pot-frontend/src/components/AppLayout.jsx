import { useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import Navbar from './Navbar';
import PublicNavbar from './PublicNavbar';
import Footer from './Footer';
import ScrollToTop from './ScrollToTop';

const PUBLIC_PATHS = ['/', '/login', '/register', '/forgot-password', '/reset-password'];

export default function AppLayout({ children }) {
  const { user } = useAuth();
  const { pathname } = useLocation();
  const isPublic = PUBLIC_PATHS.includes(pathname) && !user;

  return (
    <>
      <ScrollToTop />
      {user ? <Navbar /> : isPublic ? <PublicNavbar /> : null}
      <main className="app-main">{children}</main>
      {isPublic && <Footer />}
    </>
  );
}
