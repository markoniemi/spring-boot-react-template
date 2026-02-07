import { ItemDto } from '../types';

const API_BASE_URL = '/api';

export const itemClient = {
  async request<T>(
    endpoint: string,
    options: RequestInit & { token?: string } = {}
  ): Promise<T> {
    const { token, ...fetchOptions } = options;

    const headers = new Headers(fetchOptions.headers);

    if (!headers.has('Content-Type')) {
      headers.set('Content-Type', 'application/json');
    }

    if (token) {
      headers.set('Authorization', `Bearer ${token}`);
    }

    const response = await fetch(`${API_BASE_URL}${endpoint}`, {
      ...fetchOptions,
      headers,
    });

    if (!response.ok) {
      throw new Error(`API request failed: ${response.statusText}`);
    }

    return response.json();
  },

  async getItems(token: string): Promise<ItemDto[]> {
    return this.request<ItemDto[]>('/items', { token });
  },

  async getItem(id: number, token: string): Promise<ItemDto> {
    return this.request<ItemDto>(`/items/${id}`, { token });
  },

  async createItem(item: Omit<ItemDto, 'id' | 'createdAt' | 'updatedAt'>, token: string): Promise<ItemDto> {
    return this.request<ItemDto>('/items', {
      method: 'POST',
      body: JSON.stringify(item),
      token,
    });
  },

  async updateItem(id: number, item: Partial<ItemDto>, token: string): Promise<ItemDto> {
    return this.request<ItemDto>(`/items/${id}`, {
      method: 'PUT',
      body: JSON.stringify(item),
      token,
    });
  },

  async deleteItem(id: number, token: string): Promise<void> {
    await this.request<void>(`/items/${id}`, {
      method: 'DELETE',
      token,
    });
  },
};
