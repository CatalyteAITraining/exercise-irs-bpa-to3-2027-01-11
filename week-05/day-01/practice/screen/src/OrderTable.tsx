import { useState } from 'react';

const ORDERS = [
  { orderId: 1, item: 'desk lamp', status: 'new' },
  { orderId: 3, item: 'office chair', status: 'new' },
  { orderId: 5, item: 'back support', status: 'new' },
];

/** The orders, each with a button. No service stands behind this page, so a reload forgets everything. */
export default function OrderTable() {
  const [orders, setOrders] = useState(ORDERS);

  function sign(orderId: number) {
    setOrders(orders.map((order) => (order.orderId === orderId ? { ...order, status: 'signed' } : order)));
  }

  return (
    <main>
      <h1>Orders to sign</h1>
      <table>
        <thead>
          <tr><th scope="col">Order</th><th scope="col">Item</th><th scope="col">Status</th><th scope="col">Action</th></tr>
        </thead>
        <tbody>
          {orders.map((order) => (
            <tr key={order.orderId}>
              <td>{order.orderId}</td>
              <td>{order.item}</td>
              <td>{order.status}</td>
              <td><button type="button" aria-label={`Sign order ${order.orderId}`} onClick={() => sign(order.orderId)}>Sign</button></td>
            </tr>
          ))}
        </tbody>
      </table>
    </main>
  );
}
