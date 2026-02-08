import React from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import { useAuth } from 'react-oidc-context';
import { Container, Row, Col, Card, Button, Spinner } from 'react-bootstrap';
import { Navigation } from './Navigation';
import { Items } from '../pages/Items';
import { ItemForm } from '../pages/ItemForm';

export const Content: React.FC = () => {
    const { isAuthenticated, isLoading, error, signinRedirect } = useAuth();

    if (isLoading) {
        return (
            <Container className="d-flex justify-content-center align-items-center" style={{ height: '100vh' }}>
                <Spinner animation="border" role="status">
                    <span className="visually-hidden">Loading...</span>
                </Spinner>
            </Container>
        );
    }

    if (error) {
        return (
            <Container className="mt-5">
                <Row>
                    <Col md={6} className="mx-auto text-center">
                        <Card border="danger">
                            <Card.Body>
                                <Card.Title className="text-danger">Authentication Error</Card.Title>
                                <Card.Text>{error.message}</Card.Text>
                                <Button variant="primary" onClick={() => signinRedirect()}>
                                    Try Again
                                </Button>
                            </Card.Body>
                        </Card>
                    </Col>
                </Row>
            </Container>
        );
    }

    if (!isAuthenticated) {
        return (
            <>
                <Navigation />
                <Container className="mt-5">
                    <Row>
                        <Col md={6} className="mx-auto text-center">
                            <Card shadow-sm="true">
                                <Card.Body>
                                    <Card.Title>Welcome</Card.Title>
                                    <Card.Text>Please log in to manage your items.</Card.Text>
                                    <Button variant="primary" onClick={() => signinRedirect()}>
                                        Login with OAuth2
                                    </Button>
                                </Card.Body>
                            </Card>
                        </Col>
                    </Row>
                </Container>
            </>
        );
    }

    return (
        <>
            <Navigation />
            <Routes>
                <Route path="/" element={<Items />} />
                <Route path="/item/new" element={<ItemForm />} />
                <Route path="/item/:id" element={<ItemForm />} />
                {/* Redirect unknown routes back to home */}
                <Route path="*" element={<Navigate to="/" replace />} />
            </Routes>
        </>
    );
};
