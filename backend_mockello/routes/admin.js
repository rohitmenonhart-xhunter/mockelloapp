const express = require('express');
const { body, validationResult } = require('express-validator');
const User = require('../models/User');
const Project = require('../models/Project');
const { protect, adminOnly } = require('../middleware/auth');

const router = express.Router();

// All routes are protected and admin-only
router.use(protect, adminOnly);

// ========== CLIENT MANAGEMENT ==========

// @desc    Get all clients
// @route   GET /api/admin/clients
// @access  Private (Admin)
router.get('/clients', async (req, res, next) => {
  try {
    const { page = 1, limit = 10, search, isActive, sort = '-createdAt' } = req.query;

    // Build query
    const query = { role: 'client' };

    if (search) {
      query.$or = [
        { name: { $regex: search, $options: 'i' } },
        { email: { $regex: search, $options: 'i' } },
        { company: { $regex: search, $options: 'i' } }
      ];
    }

    if (isActive !== undefined) {
      query.isActive = isActive === 'true';
    }

    const skip = (page - 1) * limit;

    const clients = await User.find(query)
      .populate('createdBy', 'name email')
      .select('-password')
      .sort(sort)
      .skip(skip)
      .limit(parseInt(limit));

    const total = await User.countDocuments(query);

    res.status(200).json({
      success: true,
      count: clients.length,
      total,
      pagination: {
        page: parseInt(page),
        limit: parseInt(limit),
        pages: Math.ceil(total / limit)
      },
      data: clients
    });
  } catch (error) {
    next(error);
  }
});

// @desc    Create new client
// @route   POST /api/admin/clients
// @access  Private (Admin)
const createClientValidation = [
  body('name').trim().isLength({ min: 2, max: 50 }).withMessage('Name must be between 2 and 50 characters'),
  body('email').isEmail().normalizeEmail().withMessage('Please provide a valid email'),
  body('password').isLength({ min: 6 }).withMessage('Password must be at least 6 characters'),
  body('company').optional().trim().isLength({ max: 100 }).withMessage('Company name cannot exceed 100 characters'),
  body('phone').optional().isMobilePhone().withMessage('Please provide a valid phone number')
];

router.post('/clients', createClientValidation, async (req, res, next) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({
        success: false,
        message: 'Validation failed',
        errors: errors.array()
      });
    }

    const { name, email, password, company, phone, address } = req.body;

    // Check if user already exists
    const existingUser = await User.findOne({ email });
    if (existingUser) {
      return res.status(400).json({
        success: false,
        message: 'User already exists with this email'
      });
    }

    // Create client
    const client = await User.create({
      name,
      email,
      password,
      role: 'client',
      company,
      phone,
      address,
      createdBy: req.user._id
    });

    const clientData = await User.findById(client._id).select('-password');

    res.status(201).json({
      success: true,
      message: 'Client created successfully',
      data: clientData
    });
  } catch (error) {
    next(error);
  }
});

// @desc    Get single client
// @route   GET /api/admin/clients/:id
// @access  Private (Admin)
router.get('/clients/:id', async (req, res, next) => {
  try {
    const client = await User.findOne({
      _id: req.params.id,
      role: 'client'
    })
      .populate('createdBy', 'name email')
      .select('-password');

    if (!client) {
      return res.status(404).json({
        success: false,
        message: 'Client not found'
      });
    }

    // Get client's project statistics
    const projectStats = await Project.aggregate([
      { $match: { client: client._id } },
      {
        $group: {
          _id: '$status',
          count: { $sum: 1 },
          totalBudget: { $sum: '$budget.amount' }
        }
      }
    ]);

    res.status(200).json({
      success: true,
      data: {
        client,
        projectStats
      }
    });
  } catch (error) {
    next(error);
  }
});

// @desc    Update client
// @route   PUT /api/admin/clients/:id
// @access  Private (Admin)
const updateClientValidation = [
  body('name').optional().trim().isLength({ min: 2, max: 50 }).withMessage('Name must be between 2 and 50 characters'),
  body('email').optional().isEmail().normalizeEmail().withMessage('Please provide a valid email'),
  body('company').optional().trim().isLength({ max: 100 }).withMessage('Company name cannot exceed 100 characters'),
  body('phone').optional().isMobilePhone().withMessage('Please provide a valid phone number'),
  body('isActive').optional().isBoolean().withMessage('isActive must be a boolean')
];

router.put('/clients/:id', updateClientValidation, async (req, res, next) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({
        success: false,
        message: 'Validation failed',
        errors: errors.array()
      });
    }

    const allowedFields = ['name', 'email', 'company', 'phone', 'address', 'isActive'];
    const updates = {};

    allowedFields.forEach(field => {
      if (req.body[field] !== undefined) {
        updates[field] = req.body[field];
      }
    });

    const client = await User.findOneAndUpdate(
      { _id: req.params.id, role: 'client' },
      updates,
      { new: true, runValidators: true }
    ).select('-password');

    if (!client) {
      return res.status(404).json({
        success: false,
        message: 'Client not found'
      });
    }

    res.status(200).json({
      success: true,
      message: 'Client updated successfully',
      data: client
    });
  } catch (error) {
    next(error);
  }
});

// ========== PROJECT MANAGEMENT ==========

// @desc    Get all projects (admin view)
// @route   GET /api/admin/projects
// @access  Private (Admin)
router.get('/projects', async (req, res, next) => {
  try {
    const { page = 1, limit = 10, client, status, category, sort = '-createdAt' } = req.query;

    // Build query
    const query = {};

    if (client) query.client = client;
    if (status) query.status = status;
    if (category) query.category = category;

    const skip = (page - 1) * limit;

    const projects = await Project.find(query)
      .populate('client', 'name email company')
      .populate('createdBy', 'name email')
      .populate('lastUpdatedBy', 'name email')
      .sort(sort)
      .skip(skip)
      .limit(parseInt(limit));

    const total = await Project.countDocuments(query);

    res.status(200).json({
      success: true,
      count: projects.length,
      total,
      pagination: {
        page: parseInt(page),
        limit: parseInt(limit),
        pages: Math.ceil(total / limit)
      },
      data: projects
    });
  } catch (error) {
    next(error);
  }
});

// @desc    Create new project
// @route   POST /api/admin/projects
// @access  Private (Admin)
const createProjectValidation = [
  body('title').trim().isLength({ min: 2, max: 100 }).withMessage('Title must be between 2 and 100 characters'),
  body('description').trim().isLength({ min: 5, max: 1000 }).withMessage('Description must be between 5 and 1000 characters'),
  body('client').isMongoId().withMessage('Please provide a valid client ID'),
  body('category').isIn(['web-development', 'mobile-app', 'design', 'consulting', 'maintenance', 'other']).withMessage('Invalid category'),
  body('status').isIn(['past', 'ongoing', 'future', 'cancelled']).withMessage('Invalid status'),
  body('timeline.startDate').optional().isISO8601().withMessage('Please provide a valid start date'),
  body('timeline.endDate').optional().isISO8601().withMessage('Please provide a valid end date'),
  body('priority').optional().isIn(['low', 'medium', 'high', 'urgent']).withMessage('Priority must be low, medium, high, or urgent'),
  body('budget.amount').optional().isFloat({ min: 0 }).withMessage('Budget amount must be a positive number'),
  body('budget.currency').optional().isLength({ min: 3, max: 3 }).withMessage('Currency must be a 3-letter code'),
  body('technologies').optional().isArray().withMessage('Technologies must be an array'),
  body('phases').optional().isArray().withMessage('Phases must be an array')
];

router.post('/projects', createProjectValidation, async (req, res, next) => {
  try {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      console.log('Validation errors:', errors.array());
      console.log('Request body:', req.body);
      return res.status(400).json({
        success: false,
        message: 'Validation failed',
        errors: errors.array()
      });
    }

    // Verify client exists
    const clientExists = await User.findOne({ _id: req.body.client, role: 'client' });
    if (!clientExists) {
      return res.status(400).json({
        success: false,
        message: 'Client not found'
      });
    }

    // Prepare project data with defaults
    const projectData = {
      ...req.body,
      createdBy: req.user._id,
      lastUpdatedBy: req.user._id
    };

    // Set default timeline if not provided
    if (!projectData.timeline) {
      projectData.timeline = {};
    }
    
    if (!projectData.timeline.startDate) {
      projectData.timeline.startDate = new Date();
    }
    
    if (!projectData.timeline.endDate) {
      // Default to 3 months from start date
      const endDate = new Date(projectData.timeline.startDate);
      endDate.setMonth(endDate.getMonth() + 3);
      projectData.timeline.endDate = endDate;
    }

    // Set default values for optional fields
    if (!projectData.priority) {
      projectData.priority = 'medium';
    }

    if (!projectData.phases) {
      projectData.phases = [];
    }

    if (!projectData.technologies) {
      projectData.technologies = [];
    }

    const project = await Project.create(projectData);

    const populatedProject = await Project.findById(project._id)
      .populate('client', 'name email company')
      .populate('createdBy', 'name email');

    res.status(201).json({
      success: true,
      message: 'Project created successfully',
      data: populatedProject
    });
  } catch (error) {
    next(error);
  }
});

// @desc    Create new project (simplified for mobile)
// @route   POST /api/admin/projects/simple
// @access  Private (Admin)
router.post('/projects/simple', async (req, res, next) => {
  try {
    const { title, description, client, category, status } = req.body;

    // Basic validation
    if (!title || title.trim().length < 2) {
      return res.status(400).json({
        success: false,
        message: 'Title is required and must be at least 2 characters'
      });
    }

    if (!description || description.trim().length < 5) {
      return res.status(400).json({
        success: false,
        message: 'Description is required and must be at least 5 characters'
      });
    }

    if (!client) {
      return res.status(400).json({
        success: false,
        message: 'Client ID is required'
      });
    }

    // Verify client exists
    const clientExists = await User.findOne({ _id: client, role: 'client' });
    if (!clientExists) {
      return res.status(400).json({
        success: false,
        message: 'Client not found'
      });
    }

    // Create project with defaults
    const projectData = {
      title: title.trim(),
      description: description.trim(),
      client,
      category: category || 'other',
      status: status || 'future',
      priority: 'medium',
      timeline: {
        startDate: new Date(),
        endDate: new Date(Date.now() + 90 * 24 * 60 * 60 * 1000) // 90 days from now
      },
      phases: [],
      technologies: [],
      createdBy: req.user._id,
      lastUpdatedBy: req.user._id
    };

    const project = await Project.create(projectData);

    const populatedProject = await Project.findById(project._id)
      .populate('client', 'name email company')
      .populate('createdBy', 'name email');

    res.status(201).json({
      success: true,
      message: 'Project created successfully',
      data: populatedProject
    });
  } catch (error) {
    console.error('Project creation error:', error);
    next(error);
  }
});

// @desc    Get single project (admin view)
// @route   GET /api/admin/projects/:id
// @access  Private (Admin)
router.get('/projects/:id', async (req, res, next) => {
  try {
    const project = await Project.findById(req.params.id)
      .populate('client', 'name email company phone')
      .populate('createdBy', 'name email')
      .populate('lastUpdatedBy', 'name email')
      .populate('team.member', 'name email role')
      .populate('phases.notes.createdBy', 'name email');

    if (!project) {
      return res.status(404).json({
        success: false,
        message: 'Project not found'
      });
    }

    res.status(200).json({
      success: true,
      data: project
    });
  } catch (error) {
    next(error);
  }
});

// @desc    Update project
// @route   PUT /api/admin/projects/:id
// @access  Private (Admin)
router.put('/projects/:id', async (req, res, next) => {
  try {
    const updates = { ...req.body, lastUpdatedBy: req.user._id };

    const project = await Project.findByIdAndUpdate(
      req.params.id,
      updates,
      { new: true, runValidators: true }
    )
      .populate('client', 'name email company')
      .populate('createdBy', 'name email')
      .populate('lastUpdatedBy', 'name email');

    if (!project) {
      return res.status(404).json({
        success: false,
        message: 'Project not found'
      });
    }

    res.status(200).json({
      success: true,
      message: 'Project updated successfully',
      data: project
    });
  } catch (error) {
    next(error);
  }
});

// @desc    Update project phase
// @route   PUT /api/admin/projects/:id/phases/:phaseId
// @access  Private (Admin)
router.put('/projects/:id/phases/:phaseId', async (req, res, next) => {
  try {
    const { id, phaseId } = req.params;
    const updates = req.body;

    const project = await Project.findById(id);
    if (!project) {
      return res.status(404).json({
        success: false,
        message: 'Project not found'
      });
    }

    const phase = project.phases.id(phaseId);
    if (!phase) {
      return res.status(404).json({
        success: false,
        message: 'Phase not found'
      });
    }

    // Update phase fields
    Object.keys(updates).forEach(key => {
      if (updates[key] !== undefined) {
        phase[key] = updates[key];
      }
    });

    project.lastUpdatedBy = req.user._id;
    await project.save();

    const updatedProject = await Project.findById(id)
      .populate('client', 'name email company')
      .populate('createdBy', 'name email')
      .populate('lastUpdatedBy', 'name email');

    res.status(200).json({
      success: true,
      message: 'Phase updated successfully',
      data: updatedProject
    });
  } catch (error) {
    next(error);
  }
});

// @desc    Add note to project phase
// @route   POST /api/admin/projects/:id/phases/:phaseId/notes
// @access  Private (Admin)
router.post('/projects/:id/phases/:phaseId/notes', async (req, res, next) => {
  try {
    const { id, phaseId } = req.params;
    const { content } = req.body;

    if (!content || content.trim().length === 0) {
      return res.status(400).json({
        success: false,
        message: 'Note content is required'
      });
    }

    const project = await Project.findById(id);
    if (!project) {
      return res.status(404).json({
        success: false,
        message: 'Project not found'
      });
    }

    const phase = project.phases.id(phaseId);
    if (!phase) {
      return res.status(404).json({
        success: false,
        message: 'Phase not found'
      });
    }

    phase.notes.push({
      content: content.trim(),
      createdBy: req.user._id
    });

    project.lastUpdatedBy = req.user._id;
    await project.save();

    const updatedProject = await Project.findById(id)
      .populate('phases.notes.createdBy', 'name email');

    res.status(201).json({
      success: true,
      message: 'Note added successfully',
      data: updatedProject.phases.id(phaseId)
    });
  } catch (error) {
    next(error);
  }
});

// @desc    Add update to project
// @route   POST /api/admin/projects/:id/updates
// @access  Private (Admin)
router.post('/projects/:id/updates', async (req, res, next) => {
  try {
    const { id } = req.params;
    const { message } = req.body;

    if (!message || message.trim().length === 0) {
      return res.status(400).json({
        success: false,
        message: 'Update message is required'
      });
    }

    if (message.trim().length > 200) {
      return res.status(400).json({
        success: false,
        message: 'Update message cannot exceed 200 characters'
      });
    }

    const project = await Project.findById(id);
    if (!project) {
      return res.status(404).json({
        success: false,
        message: 'Project not found'
      });
    }

    // Add the update
    project.updates.push({
      message: message.trim(),
      createdBy: req.user._id,
      isVisible: true
    });

    project.lastUpdatedBy = req.user._id;
    await project.save();

    // Get the updated project with populated updates
    const updatedProject = await Project.findById(id)
      .populate('updates.createdBy', 'name email')
      .populate('client', 'name email company');

    // Get the latest update
    const latestUpdate = updatedProject.updates[updatedProject.updates.length - 1];

    res.status(201).json({
      success: true,
      message: 'Project update added successfully',
      data: {
        update: latestUpdate,
        project: {
          id: updatedProject._id,
          title: updatedProject.title,
          status: updatedProject.status,
          client: updatedProject.client
        }
      }
    });
  } catch (error) {
    console.error('Add project update error:', error);
    next(error);
  }
});

// @desc    Get project updates
// @route   GET /api/admin/projects/:id/updates
// @access  Private (Admin)
router.get('/projects/:id/updates', async (req, res, next) => {
  try {
    const { id } = req.params;
    const { page = 1, limit = 20 } = req.query;

    const project = await Project.findById(id)
      .populate('updates.createdBy', 'name email')
      .populate('client', 'name email company')
      .select('title status client updates');

    if (!project) {
      return res.status(404).json({
        success: false,
        message: 'Project not found'
      });
    }

    // Sort updates by creation date (newest first)
    const sortedUpdates = project.updates.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt));

    // Pagination
    const skip = (page - 1) * limit;
    const paginatedUpdates = sortedUpdates.slice(skip, skip + parseInt(limit));

    res.status(200).json({
      success: true,
      count: paginatedUpdates.length,
      total: project.updates.length,
      pagination: {
        page: parseInt(page),
        limit: parseInt(limit),
        pages: Math.ceil(project.updates.length / limit)
      },
      data: {
        project: {
          id: project._id,
          title: project.title,
          status: project.status,
          client: project.client
        },
        updates: paginatedUpdates
      }
    });
  } catch (error) {
    next(error);
  }
});

// @desc    Update/Edit a project update
// @route   PUT /api/admin/projects/:id/updates/:updateId
// @access  Private (Admin)
router.put('/projects/:id/updates/:updateId', async (req, res, next) => {
  try {
    const { id, updateId } = req.params;
    const { message, isVisible } = req.body;

    const project = await Project.findById(id);
    if (!project) {
      return res.status(404).json({
        success: false,
        message: 'Project not found'
      });
    }

    const update = project.updates.id(updateId);
    if (!update) {
      return res.status(404).json({
        success: false,
        message: 'Update not found'
      });
    }

    // Update fields if provided
    if (message !== undefined) {
      if (!message || message.trim().length === 0) {
        return res.status(400).json({
          success: false,
          message: 'Update message cannot be empty'
        });
      }
      if (message.trim().length > 200) {
        return res.status(400).json({
          success: false,
          message: 'Update message cannot exceed 200 characters'
        });
      }
      update.message = message.trim();
    }

    if (isVisible !== undefined) {
      update.isVisible = isVisible;
    }

    project.lastUpdatedBy = req.user._id;
    await project.save();

    const updatedProject = await Project.findById(id)
      .populate('updates.createdBy', 'name email');

    const updatedUpdate = updatedProject.updates.id(updateId);

    res.status(200).json({
      success: true,
      message: 'Project update updated successfully',
      data: updatedUpdate
    });
  } catch (error) {
    next(error);
  }
});

// @desc    Delete a project update
// @route   DELETE /api/admin/projects/:id/updates/:updateId
// @access  Private (Admin)
router.delete('/projects/:id/updates/:updateId', async (req, res, next) => {
  try {
    const { id, updateId } = req.params;

    const project = await Project.findById(id);
    if (!project) {
      return res.status(404).json({
        success: false,
        message: 'Project not found'
      });
    }

    const update = project.updates.id(updateId);
    if (!update) {
      return res.status(404).json({
        success: false,
        message: 'Update not found'
      });
    }

    // Remove the update
    project.updates.pull(updateId);
    project.lastUpdatedBy = req.user._id;
    await project.save();

    res.status(200).json({
      success: true,
      message: 'Project update deleted successfully'
    });
  } catch (error) {
    next(error);
  }
});

// @desc    Get admin dashboard statistics
// @route   GET /api/admin/dashboard/stats
// @access  Private (Admin)
router.get('/dashboard/stats', async (req, res, next) => {
  try {
    // Get total counts
    const totalClients = await User.countDocuments({ role: 'client' });
    const activeClients = await User.countDocuments({ role: 'client', isActive: true });
    const totalProjects = await Project.countDocuments();

    // Get project statistics by status
    const projectsByStatus = await Project.aggregate([
      {
        $group: {
          _id: '$status',
          count: { $sum: 1 },
          totalBudget: { $sum: '$budget.amount' }
        }
      }
    ]);

    // Get recent projects
    const recentProjects = await Project.find()
      .populate('client', 'name company')
      .sort('-createdAt')
      .limit(10)
      .select('title status client timeline.startDate overallProgress');

    // Get project statistics by category
    const projectsByCategory = await Project.aggregate([
      {
        $group: {
          _id: '$category',
          count: { $sum: 1 }
        }
      }
    ]);

    res.status(200).json({
      success: true,
      data: {
        totalClients,
        activeClients,
        totalProjects,
        projectsByStatus,
        projectsByCategory,
        recentProjects
      }
    });
  } catch (error) {
    next(error);
  }
});

module.exports = router;
