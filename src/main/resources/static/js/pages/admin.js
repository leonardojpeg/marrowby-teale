// The admin start page: only checks that the visitor is an admin; the links do the rest.
import { requireRole } from '../lib/auth.js';

requireRole('ADMIN');
