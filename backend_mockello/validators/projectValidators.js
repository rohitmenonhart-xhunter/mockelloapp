const { body } = require('express-validator');

const projectValidation = [
  body('title')
    .trim()
    .isLength({ min: 2, max: 100 })
    .withMessage('Title must be between 2 and 100 characters'),
  
  body('description')
    .trim()
    .isLength({ min: 10, max: 1000 })
    .withMessage('Description must be between 10 and 1000 characters'),
  
  body('client')
    .isMongoId()
    .withMessage('Please provide a valid client ID'),
  
  body('category')
    .isIn(['web-development', 'mobile-app', 'design', 'consulting', 'maintenance', 'other'])
    .withMessage('Invalid category'),
  
  body('status')
    .isIn(['past', 'ongoing', 'future', 'cancelled'])
    .withMessage('Invalid status'),
  
  body('priority')
    .optional()
    .isIn(['low', 'medium', 'high', 'urgent'])
    .withMessage('Priority must be low, medium, high, or urgent'),
  
  body('timeline.startDate')
    .isISO8601()
    .withMessage('Please provide a valid start date'),
  
  body('timeline.endDate')
    .isISO8601()
    .withMessage('Please provide a valid end date')
    .custom((endDate, { req }) => {
      if (new Date(endDate) <= new Date(req.body.timeline.startDate)) {
        throw new Error('End date must be after start date');
      }
      return true;
    }),
  
  body('budget.amount')
    .optional()
    .isNumeric()
    .isFloat({ min: 0 })
    .withMessage('Budget amount must be a positive number'),
  
  body('budget.currency')
    .optional()
    .isLength({ min: 3, max: 3 })
    .withMessage('Currency must be a 3-letter code (e.g., USD, EUR)')
];

const phaseValidation = [
  body('name')
    .isIn(['Phase 1', 'Phase 2', 'Phase 3'])
    .withMessage('Phase name must be Phase 1, Phase 2, or Phase 3'),
  
  body('description')
    .trim()
    .isLength({ min: 5, max: 500 })
    .withMessage('Phase description must be between 5 and 500 characters'),
  
  body('status')
    .optional()
    .isIn(['not-started', 'in-progress', 'completed', 'on-hold'])
    .withMessage('Invalid phase status'),
  
  body('startDate')
    .optional()
    .isISO8601()
    .withMessage('Please provide a valid start date'),
  
  body('endDate')
    .optional()
    .isISO8601()
    .withMessage('Please provide a valid end date'),
  
  body('estimatedDuration')
    .optional()
    .isInt({ min: 1 })
    .withMessage('Estimated duration must be at least 1 day'),
  
  body('progress')
    .optional()
    .isInt({ min: 0, max: 100 })
    .withMessage('Progress must be between 0 and 100')
];

module.exports = {
  projectValidation,
  phaseValidation
};
