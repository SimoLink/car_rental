import ReactDOM from 'react-dom/client';
import 'bootstrap/dist/css/bootstrap.min.css';
import {RouterProvider, createBrowserRouter} from 'react-router-dom'
import App from './App';

const router = createBrowserRouter([{
  path:'/ui/*',
  element:<App/>
}])

const rootElement = document.getElementById('root');
if (!rootElement) {
  throw new Error("Root element not found");
}
const root = ReactDOM.createRoot(rootElement);
root.render(
  <>
    <RouterProvider router={router}/>
  </>
);

