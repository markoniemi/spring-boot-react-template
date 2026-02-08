import React, { useEffect, useState } from 'react';
import { Container, Row, Col, Card, Button, Alert, Spinner } from 'react-bootstrap';
import { useAuth } from 'react-oidc-context';
import { itemClient } from '../services/itemClient.ts';
import { ItemDto } from '../types';
import { useNavigate } from 'react-router-dom';

export const Items: React.FC = () => {
  const { isAuthenticated, user, signinRedirect } = useAuth();
  const navigate = useNavigate();
  const [items, setItems] = useState<ItemDto[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (isAuthenticated && user?.access_token) {
      loadItems();
    }
  }, [isAuthenticated, user?.access_token]);

  const loadItems = async () => {
    if (!user?.access_token) return;

    setLoading(true);
    setError(null);

    try {
      const data = await itemClient.getItems(user.access_token);
      setItems(data);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load items');
    } finally {
      setLoading(false);
    }
  };

  const handleDelete = async (id: number) => {
    if (!user?.access_token) return;
    if (!window.confirm('Are you sure you want to delete this item?')) return;

    try {
      await itemClient.deleteItem(id, user.access_token);
      setItems(items.filter(item => item.id !== id));
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to delete item');
    }
  };

  if (!isAuthenticated) {
    return (
      <Container className="mt-5">
        <Row>
          <Col md={6} className="mx-auto text-center">
            <Card>
              <Card.Body>
                <Card.Title>Welcome</Card.Title>
                <Card.Text>Please log in to continue</Card.Text>
                <Button variant="primary" onClick={() => signinRedirect()}>
                  Login with OAuth2
                </Button>
              </Card.Body>
            </Card>
          </Col>
        </Row>
      </Container>
    );
  }

  return (
    <Container className="mt-5">
      <Row className="mb-4">
        <Col>
          <h2>Items</h2>
        </Col>
        <Col className="text-end">
          <Button variant="success" onClick={() => navigate('/item/new')}>
            Add Item
          </Button>
        </Col>
      </Row>

      {error && <Alert variant="danger">{error}</Alert>}

      {loading ? (
        <div className="text-center">
          <Spinner animation="border" role="status">
            <span className="visually-hidden">Loading...</span>
          </Spinner>
        </div>
      ) : items.length === 0 ? (
        <Alert variant="info">No items found</Alert>
      ) : (
        <Row>
          {items.map((item) => (
            <Col md={4} key={item.id} className="mb-4">
              <Card>
                <Card.Body>
                  <Card.Title>{item.name}</Card.Title>
                  <Card.Text>{item.description}</Card.Text>
                  <small className="text-muted">
                    Created: {new Date(item.createdAt).toLocaleDateString()}
                  </small>
                  <div className="mt-3">
                    <Button variant="primary" size="sm" className="me-2" onClick={() => navigate(`/item/${item.id}`)}>
                      Edit
                    </Button>
                    <Button variant="danger" size="sm" onClick={() => handleDelete(item.id)}>
                      Delete
                    </Button>
                  </div>
                </Card.Body>
              </Card>
            </Col>
          ))}
        </Row>
      )}
    </Container>
  );
};
