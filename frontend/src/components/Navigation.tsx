import React from 'react';
import { Navbar, Container, Button } from 'react-bootstrap';
import { useAuth } from 'react-oidc-context';

export const Navigation: React.FC = () => {
  const { isAuthenticated, signinRedirect, signoutRedirect } = useAuth();

  return (
    <Navbar bg="dark" data-bs-theme="dark" sticky="top">
      <Container>
        <Navbar.Brand href="#home">spring-boot-react-template</Navbar.Brand>
        <Navbar.Toggle />
        <Navbar.Collapse className="justify-content-end">
          {isAuthenticated ? (
            <Button variant="danger" size="sm" onClick={() => signoutRedirect()}>
              Logout
            </Button>
          ) : (
            <Button variant="primary" size="sm" onClick={() => signinRedirect()}>
              Login
            </Button>
          )}
        </Navbar.Collapse>
      </Container>
    </Navbar>
  );
};
