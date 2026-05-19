const { describe, it } = require('node:test');
const assert = require('node:assert');
const { ROLES, CONTENT_EDITOR_ROLES, CONTENT_REVIEWER_ROLES } = require('../src/constants/roles');

describe('roles constants', () => {
  it('has expected role names', () => {
    assert.strictEqual(ROLES.ADMIN, 'Admin');
    assert.strictEqual(ROLES.STUDENT, 'Student');
    assert.strictEqual(ROLES.CONTENT_MANAGER, 'Content Manager');
  });

  it('content editor includes Admin and CM', () => {
    assert.ok(CONTENT_EDITOR_ROLES.includes(ROLES.ADMIN));
    assert.ok(CONTENT_EDITOR_ROLES.includes(ROLES.CONTENT_MANAGER));
    assert.ok(!CONTENT_EDITOR_ROLES.includes(ROLES.STUDENT));
  });

  it('content reviewer includes Approver', () => {
    assert.ok(CONTENT_REVIEWER_ROLES.includes(ROLES.CONTENT_APPROVER));
  });
});
