import React, { useEffect, useState } from 'react';
import { Container, Form, Button, Alert, Spinner } from 'react-bootstrap';
import { useNavigate, useParams } from 'react-router-dom';
import { useAuth } from 'react-oidc-context';
import { itemClient } from '../services/itemClient';
import { ItemDto } from '../types';

export const ItemForm: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { user } = useAuth();
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [item, setItem] = useState<Partial<ItemDto>>({
    name: '',
    description: '',
  });

  const isEditMode = !!id;

  useEffect(() => {
    if (isEditMode && user?.access_token) {
      loadItem(id);
    }
  }, [isEditMode, id, user?.access_token]);

  const loadItem = async (itemId: string) => {
    if (!user?.access_token) return;

    setLoading(true);
    try {
      const data = await itemClient.getItem(Number(itemId), user.access_token);
      setItem(data);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load item');
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user?.access_token) return;

    setLoading(true);
    setError(null);

    try {
      if (isEditMode && id) {
        await itemClient.updateItem(Number(id), item, user.access_token);
      } else {
        await itemClient.createItem(item as Omit<ItemDto, 'id' | 'createdAt' | 'updatedAt'>, user.access_token);
      }
      navigate('/');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to save item');
    } finally {
      setLoading(false);
    }
  };

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
    const { name, value } = e.target;
    setItem((prev) => ({ ...prev, [name]: value }));
  };

  if (loading && isEditMode && !item.name) {
    return (
      <Container className="mt-5 text-center">
        <Spinner animation="border" />
      </Container>
    );
  }

  return (
    <Container className="mt-5">
      <h2>{isEditMode ? 'Edit Item' : 'Add New Item'}</h2>
      {error && <Alert variant="danger">{error}</Alert>}
      <Form onSubmit={handleSubmit}>
        <Form.Group className="mb-3" controlId="formName">
          <Form.Label>Name</Form.Label>
          <Form.Control
            type="text"
            placeholder="Enter item name"
            name="name"
            value={item.name || ''}
            onChange={handleChange}
            required
          />
        </Form.Group>

        <Form.Group className="mb-3" controlId="formDescription">
          <Form.Label>Description</Form.Label>
          <Form.Control
            as="textarea"
            rows={3}
            placeholder="Enter item description"
            name="description"
            value={item.description || ''}
            onChange={handleChange}
          />
        </Form.Group>

        <Button variant="primary" type="submit" disabled={loading}>
          {loading ? 'Saving...' : 'Save Item'}
        </Button>
        <Button variant="secondary" className="ms-2" onClick={() => navigate('/')}>
          Cancel
        </Button>
      </Form>
    </Container>
  );
};
