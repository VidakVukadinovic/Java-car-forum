import { useEffect, useState } from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate, Link, useLocation, useNavigate, useParams } from 'react-router-dom';
import { apiRequest, setStoredToken, getStoredToken, clearStoredToken, uploadFile } from './api';
import './App.css';

const defaultViewer = { username: 'guest', role: 'VIEWER' };
const navItems = [
  { to: '/forum', label: 'Forum' },
  { to: '/cars', label: 'Cars' },
  { to: '/admin', label: 'Admin' },
];

const withBase = (url) => {
  if (!url) return '';
  if (url.startsWith('http://') || url.startsWith('https://')) return url;
  const base = import.meta.env.VITE_API_BASE || '';
  return `${base}${url}`;
};

function App() {
  return (
    <Router>
      <Shell />
    </Router>
  );
}

function Shell() {
  const [token, setToken] = useState(getStoredToken());
  const [authUser, setAuthUser] = useState(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    // If we have a stored token but no authUser, try to fetch current user
    const tryFetchMe = async () => {
      if (!token || authUser) return;
      try {
        const me = await apiRequest('/api/auth/me', {}, token);
        setAuthUser(me);
      } catch (err) {
        // token invalid or expired — clear it
        clearStoredToken();
        setToken(null);
        setAuthUser(null);
      }
    };
    tryFetchMe();
  }, [token]);

  const onAuthSuccess = (res) => {
    const { token: tkn, user } = res;
    console.log('Auth Success - User:', user, 'Role:', user?.role);
    setToken(tkn);
    setAuthUser(user);
    setStoredToken(tkn);
  };

  const onSkip = () => {
    clearStoredToken();
    setToken(null);
    setAuthUser(defaultViewer);
  };

  const logout = () => {
    setToken(null);
    setAuthUser(null);
    clearStoredToken();
  };

  const isAuthed = !!token || !!authUser;

  return (
    <Routes>
      <Route
        path="/"
        element={
          isAuthed ? (
            <Navigate to="/forum" replace />
          ) : (
            <AuthScreen onAuthSuccess={onAuthSuccess} onSkip={onSkip} setLoading={setLoading} loading={loading} />
          )
        }
      />
      <Route
        path="/*"
        element={
          isAuthed ? (
            <AppLayout token={token} authUser={authUser} onLogout={logout} />
          ) : (
            <Navigate to="/" replace />
          )
        }
      />
    </Routes>
  );
}

function AppLayout({ token, authUser, onLogout }) {
  return (
    <div className="layout">
      <Navbar authUser={authUser} token={token} onLogout={onLogout} />
      <main className="main">
        <div className="routes-wrapper">
          <Routes>
            <Route path="/forum" element={<ForumPage token={token} authUser={authUser} />} />
            <Route path="/cars" element={<CarsPage token={token} authUser={authUser} />} />
            <Route path="/cars/:id" element={<CarDetailsPage token={token} authUser={authUser} />} />
            <Route path="/posts/:id" element={<PostDetail token={token} authUser={authUser} />} />
            <Route path="/admin" element={<AdminPage token={token} authUser={authUser} />} />
            <Route path="*" element={<Navigate to="/forum" replace />} />
          </Routes>
        </div>
      </main>
    </div>
  );
}

function Navbar({ authUser, token, onLogout }) {
  const location = useLocation();
  const role = authUser?.role || (token ? 'USER' : 'VIEWER');
  const name = authUser?.username || (token ? 'user' : 'guest');
  const isAdmin = authUser?.role === 'ADMIN';
  const visibleNavItems = navItems.filter((item) => item.to !== '/admin' || isAdmin);

  return (
    <nav className="navbar">
      <Link to="/forum" className="navbar-brand" style={{ textDecoration: 'none' }}>
        <div className="logo">CF</div>
        <div className="brand-text">
          <div className="brand-title">Car Forum</div>
        </div>
      </Link>
      <div className="navbar-menu">
        {visibleNavItems.map((item) => (
          <Link
            key={item.to}
            to={item.to}
            className={`nav-item ${location.pathname === item.to ? 'active' : ''}`}
          >
            {item.label}
          </Link>
        ))}
      </div>
      <div className="navbar-right">
        <div className="usercard">
          <div className="avatar">{name.charAt(0).toUpperCase()}</div>
          <div>
            <div className="user-name">{name}</div>
            <div className="user-role">{role}</div>
          </div>
        </div>
        {(token || authUser) && (
          <button className="ghost" onClick={onLogout}>
            Logout
          </button>
        )}
      </div>
    </nav>
  );
}

function AuthScreen({ onAuthSuccess, onSkip, loading, setLoading }) {
  const [authError, setAuthError] = useState('');
  const [showRegister, setShowRegister] = useState(false);
  const [registerForm, setRegisterForm] = useState({ username: '', name: '', email: '', password: '' });
  const [loginForm, setLoginForm] = useState({ username: '', password: '' });

  const handleRegister = async (e) => {
    e.preventDefault();
    setAuthError('');
    setLoading(true);
    try {
      const res = await apiRequest('/api/auth/register', { method: 'POST', body: registerForm }, null);
      onAuthSuccess(res);
    } catch (err) {
      setAuthError(err.message || 'Register failed');
    } finally {
      setLoading(false);
    }
  };

  const handleLogin = async (e) => {
    e.preventDefault();
    setAuthError('');
    setLoading(true);
    try {
      const res = await apiRequest('/api/auth/login', { method: 'POST', body: loginForm }, null);
      onAuthSuccess(res);
    } catch (err) {
      setAuthError(err.message || 'Login failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-wrapper">
      <div className="auth-card">
        <div className="auth-hero">
          <h1>Welcome to Car Forum</h1>
          <p>Discuss builds, share cars, and connect with the community.</p>
        </div>
        <div className="auth-forms">
          {!showRegister ? (
            <form onSubmit={handleLogin} className="form">
              <h2>Login</h2>
              <input
                required
                placeholder="Username or email"
                value={loginForm.username}
                onChange={(e) => setLoginForm({ ...loginForm, username: e.target.value })}
              />
              <input
                required
                type="password"
                placeholder="Password"
                value={loginForm.password}
                onChange={(e) => setLoginForm({ ...loginForm, password: e.target.value })}
              />
              <button type="submit" disabled={loading}>
                {loading ? '...' : 'Login'}
              </button>
              <p className="muted small">
                Don't have an account?{' '}
                <button type="button" className="link" onClick={() => setShowRegister(true)}>
                  Sign up
                </button>
              </p>
              <p className="muted small">
                Just looking?{' '}
                <button type="button" className="link" onClick={onSkip}>
                  Continue as viewer
                </button>
              </p>
              {authError && <p className="error">{authError}</p>}
            </form>
          ) : (
            <form onSubmit={handleRegister} className="form">
              <h2>Sign up</h2>
              <input
                required
                placeholder="Username"
                value={registerForm.username}
                onChange={(e) => setRegisterForm({ ...registerForm, username: e.target.value })}
              />
              <input
                required
                placeholder="Name"
                value={registerForm.name}
                onChange={(e) => setRegisterForm({ ...registerForm, name: e.target.value })}
              />
              <input
                required
                type="email"
                placeholder="Email"
                value={registerForm.email}
                onChange={(e) => setRegisterForm({ ...registerForm, email: e.target.value })}
              />
              <input
                required
                type="password"
                placeholder="Password"
                value={registerForm.password}
                onChange={(e) => setRegisterForm({ ...registerForm, password: e.target.value })}
              />
              <button type="submit" disabled={loading}>
                {loading ? '...' : 'Create account'}
              </button>
              <p className="muted small">
                Have an account?{' '}
                <button type="button" className="link" onClick={() => setShowRegister(false)}>
                  Login
                </button>
              </p>
              {authError && <p className="error">{authError}</p>}
            </form>
          )}
        </div>
      </div>
    </div>
  );
}

const CATEGORY_OPTIONS = [
  'ELEKTRICNI_AUTOMOBILI',
  'OLDTAJMERI',
  'SPORTSKI',
  'ODRZAVANJE_I_POPRAVKA',
];

function ForumPage({ token, authUser }) {
  const navigate = useNavigate();
  const [posts, setPosts] = useState([]);
  const [comments, setComments] = useState({});
  const [commentText, setCommentText] = useState({});
  const [apiError, setApiError] = useState('');
  const [newPostOpen, setNewPostOpen] = useState(false);
  const [newPost, setNewPost] = useState({ title: '', content: '', category: '' });
  const [postFiles, setPostFiles] = useState([]);
  const [filterCategory, setFilterCategory] = useState('');
  const isAuthed = !!token && authUser;

  useEffect(() => {
    loadPublic();
  }, [token]);

  const loadPublic = async () => {
    setApiError('');
    try {
      const res = await apiRequest('/api/posts/public', {}, token);
      setPosts(res);
    } catch (err) {
      setApiError(err.message || 'Failed to load posts');
    }
  };

  const createPost = async (e) => {
    e.preventDefault();
    if (!isAuthed || !authUser?.id) {
      setApiError('You must be logged in to post');
      return;
    }
    try {
      const categoriesArr = newPost.category ? [newPost.category] : [];
      // only use uploaded files for images (remove typed image URL support)
      let uploadedUrls = [];
      if (postFiles.length) {
        const uploaded = [];
        for (const f of postFiles) {
          uploaded.push(await uploadFile(f, token));
        }
        uploadedUrls = uploaded.map((u) => u.url);
      }
      const imageUrlsArr = uploadedUrls;
      await apiRequest(
        '/api/posts',
        {
          method: 'POST',
          body: {
            userId: authUser.id,
            title: newPost.title,
            content: newPost.content,
            categories: categoriesArr,
            imageUrls: imageUrlsArr,
          },
        },
        token
      );
      setNewPost({ title: '', content: '', category: '' });
      setPostFiles([]);
      setNewPostOpen(false);
      loadPublic();
    } catch (err) {
      setApiError(err.message || 'Failed to create post');
    }
  };

  const loadComments = async (postId) => {
    try {
      const res = await apiRequest(`/api/comments/post/${postId}`, {}, token);
      setComments((prev) => ({ ...prev, [postId]: res }));
    } catch (err) {
      setApiError(err.message || 'Failed to load comments');
    }
  };

  const toggleLike = async (postId, liked) => {
    if (!isAuthed) return;
    try {
      if (liked) {
        await apiRequest(`/api/posts/${postId}/likes`, { method: 'DELETE' }, token);
      } else {
        await apiRequest(`/api/posts/${postId}/likes`, { method: 'POST' }, token);
      }
      loadPublic();
    } catch (err) {
      setApiError(err.message || 'Failed to toggle like');
    }
  };

  const deletePost = async (postId) => {
    if (!window.confirm('Delete this post?')) return;
    try {
      await apiRequest(`/api/posts/${postId}`, { method: 'DELETE' }, token);
      loadPublic();
    } catch (err) {
      setApiError(err.message || 'Failed to delete post');
    }
  };

  const addComment = async (postId) => {
    if (!isAuthed || !authUser?.id) return;
    const text = commentText[postId];
    if (!text) return;
    try {
      await apiRequest(
        '/api/comments',
        {
          method: 'POST',
          body: { userId: authUser.id, postId, content: text },
        },
        token
      );
      setCommentText((prev) => ({ ...prev, [postId]: '' }));
      loadComments(postId);
    } catch (err) {
      setApiError(err.message || 'Failed to add comment');
    }
  };

  return (
    <div className="content">
      <div className="panel-header" style={{ marginBottom: '12px' }}>
        <h2>Forum</h2>
        <div className="header-actions">
          {isAuthed && (
            <button onClick={() => setNewPostOpen((v) => !v)}>
              {newPostOpen ? 'Close' : 'New Post'}
            </button>
          )}
        </div>
      </div>
      {newPostOpen && (
        <div className="panel">
          <h3>Create Post</h3>
          <form className="form" onSubmit={createPost}>
            <input
              required
              placeholder="Title"
              value={newPost.title}
              onChange={(e) => setNewPost({ ...newPost, title: e.target.value })}
            />
            <textarea
              required
              placeholder="Content"
              value={newPost.content}
              onChange={(e) => setNewPost({ ...newPost, content: e.target.value })}
              rows={3}
            />
            <select
              value={newPost.category}
              onChange={(e) => setNewPost({ ...newPost, category: e.target.value })}
            >
              <option value="">Select category</option>
              {CATEGORY_OPTIONS.map((opt) => (
                <option key={opt} value={opt}>{opt}</option>
              ))}
            </select>
            {/* image URL text input removed - use file upload instead */}
            <input
              type="file"
              multiple
              accept="image/*"
              onChange={(e) => setPostFiles(Array.from(e.target.files || []))}
            />
            <button type="submit">Publish</button>
          </form>
        </div>
      )}
      <div className="posts-cars">
        <div className="panel">
          <div className="panel-header">
            <h3>Latest Posts</h3>
            <div className="header-actions">
              <select value={filterCategory} onChange={(e) => setFilterCategory(e.target.value)}>
                <option value="">All categories</option>
                {CATEGORY_OPTIONS.map((opt) => (
                  <option key={opt} value={opt}>{opt}</option>
                ))}
              </select>
            </div>
          </div>
          {apiError && <p className="error">{apiError}</p>}
          <div className="card-grid fullwidth post-grid">
            {posts
              .filter((p) => !filterCategory || p.categories?.includes(filterCategory))
              .map((p) => (
              <div className="post-card" key={p.id} onClick={() => navigate(`/posts/${p.id}`)} style={{ cursor: "pointer" }}>
                {p.imageUrls?.length ? (
                  <div className="thumb-wrapper">
                    <img className="thumb" src={withBase(p.imageUrls[0])} alt={p.title} />
                  </div>
                ) : (
                  <div className="thumb-wrapper placeholder">No image</div>
                )}
                <div className="list-title">{p.title}</div>
                <div className="list-body">{p.content?.slice(0, 140) || ''}</div>
                <div className="list-meta">By user #{p.user?.id ?? 'n/a'} - {p.categories?.join(', ')}</div>
                <div className="post-actions">
                  <button
                    className={`ghost ${p.likedByCurrentUser ? 'active' : ''}`}
                    onClick={(e) => { e.stopPropagation(); toggleLike(p.id, p.likedByCurrentUser); }}
                    disabled={!isAuthed}
                  >
                    Like {p.likeCount ?? 0}
                  </button>
                  <button className="ghost" onClick={(e) => { e.stopPropagation(); loadComments(p.id); }}>Comments</button>
                  {isAuthed && authUser && (authUser.role === 'ADMIN' || authUser.id === p.user?.id) && (
                    <button className="ghost" onClick={(e) => { e.stopPropagation(); deletePost(p.id); }}>Delete</button>
                  )}
                </div>
                {comments[p.id]?.length ? (
                  <ul className="comment-list" onClick={(e) => e.stopPropagation()}>
                    {comments[p.id].map((c) => (
                      <li key={c.id}>
                        <div className="comment-meta">User #{c.user?.id ?? 'n/a'}</div>
                        <div className="comment-body">{c.content}</div>
                      </li>
                    ))}
                  </ul>
                ) : null}
                {isAuthed && (
                  <div className="comment-form" onClick={(e) => e.stopPropagation()}>
                    <input
                      placeholder="Add a comment"
                      value={commentText[p.id] || ''}
                      onChange={(e) => setCommentText((prev) => ({ ...prev, [p.id]: e.target.value }))}
                    />
                    <button onClick={() => addComment(p.id)}>Post</button>
                  </div>
                )}
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}

function PostDetail({ token, authUser }) {
  const { id } = useParams();
  const navigate = useNavigate();
  const [post, setPost] = useState(null);
  const [comments, setComments] = useState([]);
  const [commentText, setCommentText] = useState('');
  const [apiError, setApiError] = useState('');
  const [loading, setLoading] = useState(true);
  const isAuthed = !!token && authUser;

  useEffect(() => {
    loadPost();
    loadPostComments();
  }, [id, token]);

  const loadPost = async () => {
    setLoading(true);
    setApiError('');
    try {
      const res = await apiRequest(`/api/posts/${id}`, {}, token);
      setPost(res);
    } catch (err) {
      setApiError(err.message || 'Failed to load post');
    } finally {
      setLoading(false);
    }
  };

  const loadPostComments = async () => {
    try {
      const res = await apiRequest(`/api/comments/post/${id}`, {}, token);
      setComments(res);
    } catch (err) {
      setApiError(err.message || 'Failed to load comments');
    }
  };

  const toggleLike = async () => {
    if (!isAuthed) return;
    try {
      if (post?.likedByCurrentUser) {
        await apiRequest(`/api/posts/${id}/likes`, { method: 'DELETE' }, token);
      } else {
        await apiRequest(`/api/posts/${id}/likes`, { method: 'POST' }, token);
      }
      loadPost();
    } catch (err) {
      setApiError(err.message || 'Failed to toggle like');
    }
  };

  const submitComment = async (e) => {
    e.preventDefault();
    if (!isAuthed || !commentText.trim()) return;
    try {
      await apiRequest(
        '/api/comments',
        { method: 'POST', body: { userId: authUser.id, postId: Number(id), content: commentText.trim() } },
        token
      );
      setCommentText('');
      loadPostComments();
    } catch (err) {
      setApiError(err.message || 'Failed to add comment');
    }
  };

  const deletePost = async () => {
    if (!window.confirm('Delete this post?')) return;
    try {
      await apiRequest(`/api/posts/${id}`, { method: 'DELETE' }, token);
      navigate('/forum');
    } catch (err) {
      setApiError(err.message || 'Failed to delete post');
    }
  };

  if (loading) {
    return (
      <div className="content">
        <div className="panel">Loading post...</div>
      </div>
    );
  }

  if (!post) {
    return (
      <div className="content">
        <div className="panel">
          {apiError && <p className="error">{apiError}</p>}
          <button onClick={() => navigate('/forum')}>Back to Forum</button>
        </div>
      </div>
    );
  }

  const mainImage = post.imageUrls?.[0] || post.images?.[0]?.imageUrl;

  return (
    <div className="content">
      <button onClick={() => navigate('/forum')} style={{ marginBottom: '20px' }}>
        Back to Forum
      </button>
      <div className="panel">
        <div className="detail-image">
          {mainImage ? (
            <img src={withBase(mainImage)} alt={post.title} />
          ) : (
            <div className="car-thumb placeholder">No image</div>
          )}
        </div>
        <h2>{post.title}</h2>
        <div className="list-meta" style={{ marginBottom: '12px' }}>
          By user #{post.user?.id ?? 'n/a'} {post.categories?.length ? `• ${post.categories.join(', ')}` : ''}
        </div>
        <p style={{ marginBottom: '16px' }}>{post.content}</p>
        <div className="post-actions">
          <button className={`ghost ${post.likedByCurrentUser ? 'active' : ''}`} onClick={toggleLike} disabled={!isAuthed}>
            Like {post.likeCount ?? 0}
          </button>
          {isAuthed && authUser && (authUser.role === 'ADMIN' || authUser.id === post.user?.id) && (
            <button className="ghost" onClick={deletePost}>
              Delete
            </button>
          )}
        </div>

        <div style={{ marginTop: '24px' }}>
          <h3>Comments</h3>
          {comments.length === 0 && <p className="muted">No comments yet.</p>}
          <ul className="comment-list">
            {comments.map((c) => (
              <li key={c.id}>
                <div className="comment-meta">User #{c.user?.id ?? 'n/a'}</div>
                <div className="comment-body">{c.content}</div>
              </li>
            ))}
          </ul>
          {isAuthed && (
            <form className="comment-form" onSubmit={submitComment}>
              <input
                placeholder="Add a comment"
                value={commentText}
                onChange={(e) => setCommentText(e.target.value)}
              />
              <button type="submit">Post</button>
            </form>
          )}
        </div>
      </div>
    </div>
  );
}

function CarsPage({ token, authUser }) {
  const [cars, setCars] = useState([]);
  const [apiError, setApiError] = useState('');
  const [newCarOpen, setNewCarOpen] = useState(false);
  const [newCar, setNewCar] = useState({ brand: '', model: '', year: '', price: '', imageFile: null });
  const navigate = useNavigate();
  const isAuthed = !!token && authUser;

  useEffect(() => {
    loadCars();
  }, [token]);

  const loadCars = async () => {
    setApiError('');
    try {
      const res = await apiRequest('/api/cars', {}, token);
      setCars(res);
    } catch (err) {
      setApiError(err.message || 'Failed to load cars');
    }
  };

  const createCar = async (e) => {
    e.preventDefault();
    if (!isAuthed || !authUser?.id) {
      setApiError('You must be logged in to add a car');
      return;
    }
    let imageUrls = [];
    try {
      if (newCar.imageFile) {
        const upload = await uploadFile(newCar.imageFile, token);
        imageUrls = [upload.url];
      }
      await apiRequest(
        '/api/cars',
        {
          method: 'POST',
          body: {
            userId: authUser.id,
            brand: newCar.brand,
            model: newCar.model,
            year: newCar.year ? Number(newCar.year) : null,
            price: newCar.price ? Number(newCar.price) : null,
            imageUrls,
          },
        },
        token
      );
      setNewCar({ brand: '', model: '', year: '', price: '', imageFile: null });
      setNewCarOpen(false);
      loadCars();
    } catch (err) {
      setApiError(err.message || 'Failed to add car');
    }
  };

  const deleteCarLocal = async (carId) => {
    if (!window.confirm('Delete this car?')) return;
    try {
      await apiRequest(`/api/cars/${carId}`, { method: 'DELETE' }, token);
      loadCars();
    } catch (err) {
      setApiError(err.message || 'Failed to delete car');
    }
  };

  return (
    <div className="content">
      <div className="panel-header" style={{ marginBottom: '12px' }}>
        <h2>Cars</h2>
        <div className="header-actions">
          {isAuthed && (
            <button onClick={() => setNewCarOpen((v) => !v)}>
              {newCarOpen ? 'Close' : 'Add Car'}
            </button>
          )}
        </div>
      </div>
      {newCarOpen && (
        <div className="panel fullwidth">
          <h3>Add Car</h3>
          <form className="form" onSubmit={createCar}>
            <input
              required
              placeholder="Brand"
              value={newCar.brand}
              onChange={(e) => setNewCar({ ...newCar, brand: e.target.value })}
            />
            <input
              required
              placeholder="Model"
              value={newCar.model}
              onChange={(e) => setNewCar({ ...newCar, model: e.target.value })}
            />
            <input
              placeholder="Year"
              value={newCar.year}
              onChange={(e) => setNewCar({ ...newCar, year: e.target.value })}
            />
            <input
              placeholder="Price"
              value={newCar.price}
              onChange={(e) => setNewCar({ ...newCar, price: e.target.value })}
            />
            <input
              type="file"
              accept="image/*"
              onChange={(e) => setNewCar({ ...newCar, imageFile: e.target.files?.[0] || null })}
            />
            <button type="submit">Save Car</button>
          </form>
        </div>
      )}
      {apiError && <p className="error">{apiError}</p>}
      <div className="card-grid fullwidth">
        {cars.map((c) => (
          <div 
            className="car-card wide" 
            key={c.id}
            style={{ cursor: 'pointer' }}
            onClick={() => navigate(`/cars/${c.id}`)}
          >
            <div className={`car-thumb-wrapper wide ${!c.images?.length ? 'placeholder' : ''}`}>
              {c.images?.length ? (
                <img className="car-thumb wide" src={withBase(c.images[0].imageUrl)} alt={c.model} />
              ) : (
                <div className="car-thumb placeholder wide">No image</div>
              )}
            </div>
            <div className="car-meta">
              <div className="list-title">
                {c.brand} {c.model}
              </div>
              <div className="list-body">{c.year || 'Year n/a'} - ${c.price ?? 'n/a'}</div>
              <div className="list-meta">Owner: user #{c.user?.id ?? 'n/a'}</div>
              {isAuthed && authUser && (authUser.role === 'ADMIN' || authUser.id === c.user?.id) && (
                <div style={{ marginTop: '8px' }}>
                  <button
                    className="ghost"
                    onClick={(e) => { e.stopPropagation(); deleteCarLocal(c.id); }}
                  >
                    Delete
                  </button>
                </div>
              )}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}

function CarDetailsPage({ token, authUser }) {
  const { id } = useParams();
  const navigate = useNavigate();
  const [car, setCar] = useState(null);
  const [apiError, setApiError] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadCar();
  }, [id, token]);

  const loadCar = async () => {
    setLoading(true);
    setApiError('');
    try {
      const res = await apiRequest(`/api/cars/${id}`, {}, token);
      setCar(res);
    } catch (err) {
      setApiError(err.message || 'Failed to load car');
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="content">
        <div className="panel">Loading car details...</div>
      </div>
    );
  }

  if (!car) {
    return (
      <div className="content">
        <div className="panel">
          {apiError && <p className="error">{apiError}</p>}
          <button onClick={() => navigate('/cars')}>Back to Cars</button>
        </div>
      </div>
    );
  }

  return (
    <div className="content">
      <button onClick={() => navigate('/cars')} style={{ marginBottom: '20px' }}>
        Back to Cars
      </button>
      <div className="panel">
        <div className="detail-image">
          {car.images?.length ? (
            <img
              src={withBase(car.images[0].imageUrl)}
              alt={car.model}
            />
          ) : (
            <div className="car-thumb placeholder">No image</div>
          )}
        </div>

        <h2>{car.brand} {car.model}</h2>

        <div style={{ marginBottom: '20px' }}>
          <p><strong>Year:</strong> {car.year || 'N/A'}</p>
          <p><strong>Price:</strong> ${car.price ?? 'N/A'}</p>
          <p><strong>Owner:</strong> User #{car.user?.id ?? 'N/A'}</p>
          {car.user?.username && <p><strong>Owner Name:</strong> {car.user.username}</p>}
        </div>

        {car.images && car.images.length > 1 && (
          <div>
            <h3>More Images</h3>
            <div className="detail-thumbs">
              {car.images.map((img, idx) => (
                <div className="mini-thumb" key={idx}>
                  <img
                    src={withBase(img.imageUrl)}
                    alt={`${car.model} ${idx}`}
                  />
                </div>
              ))}
            </div>
          </div>
        )}
      </div>
    </div>
  );
}

function AdminPage({ token, authUser }) {
  const [users, setUsers] = useState([]);
  const [apiError, setApiError] = useState('');
  const [newUser, setNewUser] = useState({ username: '', name: '', email: '', password: '' });
  const isAdmin = authUser?.role === 'ADMIN';
  console.log('AdminPage - authUser:', authUser, 'isAdmin:', isAdmin, 'role:', authUser?.role);

  useEffect(() => {
    if (isAdmin) {
      loadUsers();
    }
  }, [token, authUser]);

  useEffect(() => {
    if (!isAdmin) return;
    const interval = setInterval(() => {
      loadUsers();
    }, 15000);
    return () => clearInterval(interval);
  }, [isAdmin, token]);

  const loadUsers = async () => {
    setApiError('');
    try {
      const res = await apiRequest('/api/admin/users', {}, token);
      let postCounts = {};
      try {
        const posts = await apiRequest('/api/posts/public', {}, token);
        postCounts = posts.reduce((acc, p) => {
          const uid = p.user?.id;
          if (uid) acc[uid] = (acc[uid] || 0) + 1;
          return acc;
        }, {});
      } catch (err) {
        console.warn('Unable to fetch posts for counts', err);
      }
      const enriched = res.map((u) => ({
        ...u,
        postCount: postCounts[u.id] ?? u.postCount ?? 0,
      }));
      setUsers(enriched);
    } catch (err) {
      setApiError(err.message || 'Failed to load users');
    }
  };

  const changeRole = async (id, role) => {
    try {
      await apiRequest(`/api/admin/users/${id}/role?role=${role}`, { method: 'PUT' }, token);
      loadUsers();
    } catch (err) {
      setApiError(err.message || 'Failed to update role');
    }
  };

  const createUser = async (e) => {
    e.preventDefault();
    setApiError('');
    try {
      await apiRequest('/api/admin/users', { method: 'POST', body: newUser }, token);
      setNewUser({ username: '', name: '', email: '', password: '' });
      loadUsers();
    } catch (err) {
      setApiError(err.message || 'Failed to create user');
    }
  };

  const deleteUser = async (id) => {
    if (!window.confirm('Delete this user?')) return;
    try {
      await apiRequest(`/api/admin/users/${id}`, { method: 'DELETE' }, token);
      loadUsers();
    } catch (err) {
      setApiError(err.message || 'Failed to delete user');
    }
  };

  if (!isAdmin) {
    return (
      <div className="content">
        <div className="panel">
          <h3>Admin</h3>
          <p>You need ADMIN role to view this page.</p>
        </div>
      </div>
    );
  }

  return (
    <div className="content">
      <div className="panel-header" style={{ marginBottom: '12px' }}>
        <h2>Users</h2>
      </div>
      {apiError && <p className="error">{apiError}</p>}
      <div className="panel-grid">
        <div className="panel">
          <h3>Create user</h3>
          <form className="form" onSubmit={createUser}>
            <input
              required
              placeholder="Username"
               value={newUser.username}
              onChange={(e) => setNewUser({ ...newUser, username: e.target.value })}
            />
            <input
              required
              placeholder="Name"
              value={newUser.name}
              onChange={(e) => setNewUser({ ...newUser, name: e.target.value })}
            />
            <input
              required
              type="email"
              placeholder="Email"
              value={newUser.email}
              onChange={(e) => setNewUser({ ...newUser, email: e.target.value })}
            />
            <input
              required
              type="password"
              placeholder="Password"
              value={newUser.password}
              onChange={(e) => setNewUser({ ...newUser, password: e.target.value })}
            />
            <button type="submit">Create</button>
          </form>
        </div>
        <div className="panel fullwidth">
          <h3>User list</h3>
          <div className="table-responsive">
            <table className="table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Username</th>
                  <th>Email</th>
                  <th>Role</th>
                  <th>Posts</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {users.map((u) => (
                  <tr key={u.id}>
                    <td>{u.id}</td>
                    <td>{u.username}</td>
                    <td>{u.email || 'no email'}</td>
                    <td>{u.role}</td>
                    <td>{u.postCount ?? 0}</td>
                    <td className="actions">
                      <select
                        value={u.role ?? 'USER'}
                        onChange={(e) => changeRole(u.id, e.target.value)}
                      >
                        <option value="USER">USER</option>
                        <option value="ADMIN">ADMIN</option>
                        <option value="VIEWER">VIEWER</option>
                      </select>
                      <button className="ghost" onClick={() => deleteUser(u.id)}>Delete</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  );
}

export default App;


















