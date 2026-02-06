import React from 'react';
import { Navbar, Container, Button } from 'react-bootstrap';
import { useAuth } from '../context/AuthContext';

export const Navigation: React.FC = () => {
  const { isAuthenticated, login, logout } = useAuth();

  return (
    <Navbar bg="dark" data-bs-theme="dark" sticky="top">
      <Container>
        <Navbar.Brand href="#home">Monolith App</Navbar.Brand>
        <Navbar.Toggle />
        <Navbar.Collapse className="justify-content-end">
          {isAuthenticated ? (
            <Button variant="danger" size="sm" onClick={logout}>
              Logout
            </Button>
          ) : (
            <Button variant="primary" size="sm" onClick={login}>
              Login
            </Button>
          )}
        </Navbar.Collapse>
      </Container>
    </Navbar>
  );
};
