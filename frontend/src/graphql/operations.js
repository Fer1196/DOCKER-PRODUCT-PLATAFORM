import { gql } from '@apollo/client';

export const LOGIN = gql`
  mutation Login($email: String!, $password: String!) {
    login(email: $email, password: $password) {
      token
      user { id name email role }
    }
  }
`;

export const REGISTER = gql`
  mutation Register($name: String!, $email: String!, $password: String!) {
    register(name: $name, email: $email, password: $password) {
      token
      user { id name email role }
    }
  }
`;

export const GET_PRODUCTS = gql`
  query GetProducts {
    products { id name description price stock }
  }
`;

export const GET_PRODUCT = gql`
  query GetProduct($id: ID!) {
    product(id: $id) { id name description price stock }
  }
`;

export const CREATE_PRODUCT = gql`
  mutation CreateProduct($name: String!, $description: String, $price: Float!, $stock: Int!) {
    createProduct(name: $name, description: $description, price: $price, stock: $stock) {
      id name description price stock
    }
  }
`;

export const DELETE_PRODUCT = gql`
  mutation DeleteProduct($id: ID!) {
    deleteProduct(id: $id)
  }
`;

export const CREATE_ORDER = gql`
  mutation CreateOrder($userId: ID!, $items: [OrderItemInput!]!) {
    createOrder(userId: $userId, items: $items) {
      id status total createdAt
      items { productName quantity unitPrice }
    }
  }
`;

export const GET_MY_ORDERS = gql`
  query GetMyOrders($userId: ID!) {
    ordersByUser(userId: $userId) {
      id status total createdAt
      items { productId productName quantity unitPrice }
    }
  }
`;

export const CANCEL_ORDER = gql`
  mutation CancelOrder($id: ID!) {
    cancelOrder(id: $id) { id status }
  }
`;
