/**
 * HTTP security smoke tests — không cần database
 */
process.env.NODE_ENV = 'test';
process.env.JWT_SECRET = 'test_jwt_secret_minimum_32_characters_long';

const { describe, it, before } = require('node:test');
const assert = require('node:assert');
const request = require('supertest');
const { createApp } = require('../src/createApp');

describe('HTTP security', () => {
  let app;

  before(() => {
    app = createApp();
  });

  it('GET /api/health returns 200', async () => {
    const res = await request(app).get('/api/health');
    assert.strictEqual(res.status, 200);
    assert.strictEqual(res.body.success, true);
    assert.ok(res.body.data.timestamp);
  });

  it('unknown route returns 404', async () => {
    const res = await request(app).get('/api/does-not-exist-route');
    assert.strictEqual(res.status, 404);
    assert.strictEqual(res.body.success, false);
  });

  it('protected route without token returns 401', async () => {
    const res = await request(app).get('/api/users');
    assert.strictEqual(res.status, 401);
    assert.strictEqual(res.body.success, false);
  });

  it('login without credentials returns 400', async () => {
    const res = await request(app)
      .post('/api/auth/login')
      .send({});
    assert.strictEqual(res.status, 400);
    assert.strictEqual(res.body.success, false);
  });

  it('register with invalid email returns 400', async () => {
    const res = await request(app)
      .post('/api/auth/register')
      .send({ fullName: 'Test User', email: 'not-email', password: '123456' });
    assert.strictEqual(res.status, 400);
    assert.strictEqual(res.body.success, false);
  });

  it('check-email without email returns 400', async () => {
    const res = await request(app).get('/api/auth/check-email');
    assert.strictEqual(res.status, 400);
    assert.strictEqual(res.body.success, false);
  });

  it('does not expose x-powered-by', async () => {
    const res = await request(app).get('/api/health');
    assert.strictEqual(res.headers['x-powered-by'], undefined);
  });
});
