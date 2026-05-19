const { describe, it } = require('node:test');
const assert = require('node:assert');
const { ok, fail, created } = require('../src/utils/apiResponse');

function mockRes() {
  const res = { statusCode: 200, body: null };
  res.status = (code) => { res.statusCode = code; return res; };
  res.json = (body) => { res.body = body; return res; };
  return res;
}

describe('apiResponse', () => {
  it('ok returns success with data', () => {
    const res = mockRes();
    ok(res, { id: 1 }, 'OK');
    assert.strictEqual(res.statusCode, 200);
    assert.strictEqual(res.body.success, true);
    assert.deepStrictEqual(res.body.data, { id: 1 });
    assert.strictEqual(res.body.message, 'OK');
  });

  it('fail returns error message', () => {
    const res = mockRes();
    fail(res, 'Lỗi', 400);
    assert.strictEqual(res.statusCode, 400);
    assert.strictEqual(res.body.success, false);
    assert.strictEqual(res.body.message, 'Lỗi');
  });

  it('created returns 201', () => {
    const res = mockRes();
    created(res, { id: 2 }, 'Created');
    assert.strictEqual(res.statusCode, 201);
    assert.strictEqual(res.body.success, true);
  });
});
