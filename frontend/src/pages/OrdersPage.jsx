import { useQuery, useMutation } from '@apollo/client';
import { GET_MY_ORDERS, CANCEL_ORDER } from '../graphql/operations';
import { useAuth } from '../context/AuthContext';

export default function OrdersPage() {
  const { user } = useAuth();
  const { data, loading, refetch } = useQuery(GET_MY_ORDERS, {
    variables: { userId: user?.id },
    skip: !user,
  });

  const [cancelOrder] = useMutation(CANCEL_ORDER, { onCompleted: () => refetch() });

  if (loading) return <div className="loading">Cargando pedidos...</div>;

  const statusColors = {
    PENDING: '#f59e0b', CONFIRMED: '#3b82f6', SHIPPED: '#8b5cf6',
    DELIVERED: '#10b981', CANCELLED: '#ef4444'
  };

  return (
    <div className="page">
      <h1>Mis Pedidos</h1>
      {data?.ordersByUser.length === 0 && (
        <p className="empty">No tienes pedidos aún.</p>
      )}
      <div className="orders-list">
        {data?.ordersByUser.map(order => (
          <div key={order.id} className="order-card">
            <div className="order-header">
              <span className="order-id">#{order.id.slice(0, 8)}...</span>
              <span className="order-status" style={{ color: statusColors[order.status] }}>
                {order.status}
              </span>
              <span className="order-date">{new Date(order.createdAt).toLocaleDateString()}</span>
            </div>
            <div className="order-items">
              {order.items.map((item, i) => (
                <div key={i} className="order-item">
                  <span>{item.productName}</span>
                  <span>x{item.quantity}</span>
                  <span>${(item.unitPrice * item.quantity).toFixed(2)}</span>
                </div>
              ))}
            </div>
            <div className="order-footer">
              <strong>Total: ${order.total.toFixed(2)}</strong>
              {order.status === 'PENDING' && (
                <button onClick={() => cancelOrder({ variables: { id: order.id } })}
                  className="btn-danger btn-sm">
                  Cancelar
                </button>
              )}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
