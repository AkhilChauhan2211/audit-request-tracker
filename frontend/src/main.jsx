import { useState } from 'react';
import { createRoot } from 'react-dom/client';
import AuditForm from './AuditForm.jsx';
import AuditList from './AuditList.jsx';
import './styles.css';

function App() {
  const [created, setCreated] = useState(0);
  return (
    <main>
      <h1>Audit request tracker</h1>
      <AuditForm onCreated={() => setCreated((n) => n + 1)} />
      <AuditList key={created} />
    </main>
  );
}

createRoot(document.getElementById('root')).render(<App />);
