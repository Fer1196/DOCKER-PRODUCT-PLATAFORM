import { useState } from 'react';
import { useQuery, useMutation } from '@apollo/client';
import { GET_PRODUCTS, DELETE_PRODUCT, CREATE_PRODUCT, CREATE_ORDER } from '../graphql/operations';
import { useAuth } from '../context/AuthContext';

export default function ProductsPage() {
  const { user } = useAuth();
  const { data, loading, refetch } = useQuery(GET_PRODUCTS);
  const [cart, setCart] = useState([]);
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({ name: '', description: '', price: '', stock: '' });
  const [message, setMessage] = useState('');

  const [deleteProduct] = useMutation(DELETE_PRODUCT, {
    onCompleted: () => refetch(),
  });

  const [createProduct] = useMutation(CREATE_PRODUCT, {
    onCompleted: () => { refetch(); setShowForm(false); setForm({ name: '', description: '', price: '', stock: '' }); },
  });

  const [createOrder] = useMutation(CREATE_ORDER, {
    onCompleted: () => { setCart([]); setMessage('¡Pedido creado con éxito!'); },
    onError: (err) => setMessage('Error: ' + err.message),
  });

  const addToCart = (product) => {
    const existing = cart.find(c => c.productId === product.id);
    if (existing) {
      setCart(cart.map(c => c.productId === product.id ? { ...c, quantity: c.quantity + 1 } : c));
    } else {
      setCart([...cart, { productId: product.id, name: product.name, price: product.price, quantity: 1 }]);
    }
  };

  const placeOrder = () => {
    if (!user) return;
    const items = cart.map(c => ({ productId: c.productId, quantity: c.quantity }));
    createOrder({ variables: { userId: user.id, items } });
  };

  if (loading) return <div className="loading">Cargando productos...</div>;

  return (
    <div className="page">
      <div className="page-header">
        <h1>Productos</h1>
        {user?.role === 'ADMIN' && (
          <button onClick={() => setShowForm(!showForm)} className="btn-primary">
            + Nuevo Producto
          </button>
        )}
      </div>

      {message && <div className="success-msg">{message}</div>}

      {showForm && (
        <div className="form-card">
          <h3>Nuevo Producto</h3>
          <input placeholder="Nombre" value={form.name}
            onChange={e => setForm({ ...form, name: e.target.value })} />
          <input placeholder="Descripción" value={form.description}
            onChange={e => setForm({ ...form, description: e.target.value })} />
          <input type="number" placeholder="Precio" value={form.price}
            onChange={e => setForm({ ...form, price: e.target.value })} />
          <input type="number" placeholder="Stock" value={form.stock}
            onChange={e => setForm({ ...form, stock: e.target.value })} />
          <button onClick={() => createProduct({ variables: {
            name: form.name, description: form.description,
            price: parseFloat(form.price), stock: parseInt(form.stock)
          }})}>Guardar</button>
        </div>
      )}

      <div className="product-grid">
        {data?.products.map(product => (
          <div key={product.id} className="product-card">
            <h3>{product.name}</h3>
            <p>{product.description}</p>
            <div className="product-footer">
              <span className="price">${product.price.toFixed(2)}</span>
              <span className="stock">Stock: {product.stock}</span>
            </div>
            <div className="product-actions">
              <button onClick={() => addToCart(product)} className="btn-add"
                disabled={product.stock === 0}>
                {product.stock === 0 ? 'Sin stock' : 'Agregar al carrito'}
              </button>
              {user?.role === 'ADMIN' && (
                <button onClick={() => deleteProduct({ variables: { id: product.id } })}
                  className="btn-danger">Eliminar</button>
              )}
            </div>
          </div>
        ))}
      </div>

      {cart.length > 0 && (
        <div className="cart">
          <h2>Carrito ({cart.length} items)</h2>
          {cart.map(item => (
            <div key={item.productId} className="cart-item">
              <span>{item.name}</span>
              <span>x{item.quantity}</span>
              <span>${(item.price * item.quantity).toFixed(2)}</span>
            </div>
          ))}
          <div className="cart-total">
            Total: ${cart.reduce((sum, i) => sum + i.price * i.quantity, 0).toFixed(2)}
          </div>
          <button onClick={placeOrder} className="btn-primary">Realizar Pedido</button>
          <button onClick={() => setCart([])} className="btn-secondary">Vaciar</button>
        </div>
      )}
    </div>
  );
}
