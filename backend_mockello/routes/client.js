const express = require('express');
const Project = require('../models/Project');
const { protect, clientOnly } = require('../middleware/auth');

const router = express.Router();

// All routes are protected and client-only
router.use(protect);

// @desc    Get all projects for the logged-in client
// @route   GET /api/client/projects
// @access  Private (Client)
router.get('/projects', async (req, res, next) => {
  try {
    const { status, category, page = 1, limit = 10, sort = '-createdAt' } = req.query;

    // Build query
    const query = { client: req.user._id };

    if (status) {
      query.status = status;
    }

    if (category) {
      query.category = category;
    }

    // Calculate skip value for pagination
    const skip = (page - 1) * limit;

    // Execute query
    const projects = await Project.find(query)
      .populate('createdBy', 'name email')
      .populate('lastUpdatedBy', 'name email')
      .populate('team.member', 'name email role')
      .sort(sort)
      .skip(skip)
      .limit(parseInt(limit));

    // Get total count for pagination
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

// @desc    Get project timeline/calendar view
// @route   GET /api/client/projects/timeline
// @access  Private (Client)
router.get('/projects/timeline', async (req, res, next) => {
  try {
    const { startDate, endDate } = req.query;
    
    let dateFilter = {};
    if (startDate || endDate) {
      dateFilter['timeline.startDate'] = {};
      if (startDate) dateFilter['timeline.startDate'].$gte = new Date(startDate);
      if (endDate) dateFilter['timeline.startDate'].$lte = new Date(endDate);
    }

    const projects = await Project.find({
      client: req.user._id,
      ...dateFilter
    })
      .select('title status timeline overallProgress phases priority')
      .sort('timeline.startDate');

    res.status(200).json({
      success: true,
      count: projects.length,
      data: projects
    });
  } catch (error) {
    next(error);
  }
});

// @desc    Get recent updates for all client projects
// @route   GET /api/client/updates/recent
// @access  Private (Client)
router.get('/updates/recent', async (req, res, next) => {
  try {
    const { limit = 10 } = req.query;

    const projects = await Project.find({
      client: req.user._id
    })
      .populate('updates.createdBy', 'name email')
      .select('title status updates');

    // Collect all visible updates from all projects
    const allUpdates = [];
    projects.forEach(project => {
      project.updates
        .filter(update => update.isVisible)
        .forEach(update => {
          allUpdates.push({
            ...update.toObject(),
            project: {
              id: project._id,
              title: project.title,
              status: project.status
            }
          });
        });
    });

    // Sort by creation date (newest first) and limit
    const recentUpdates = allUpdates
      .sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
      .slice(0, parseInt(limit));

    res.status(200).json({
      success: true,
      count: recentUpdates.length,
      data: recentUpdates
    });
  } catch (error) {
    next(error);
  }
});

// @desc    Get single project by ID
// @route   GET /api/client/projects/:id
// @access  Private (Client)
router.get('/projects/:id', async (req, res, next) => {
  try {
    const project = await Project.findOne({
      _id: req.params.id,
      client: req.user._id
    })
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

// @desc    Get projects by status (past, ongoing, future)
// @route   GET /api/client/projects/status/:status
// @access  Private (Client)
router.get('/projects/status/:status', async (req, res, next) => {
  try {
    const { status } = req.params;
    const { page = 1, limit = 10, sort = '-createdAt' } = req.query;

    // Validate status
    const validStatuses = ['past', 'ongoing', 'future', 'cancelled'];
    if (!validStatuses.includes(status)) {
      return res.status(400).json({
        success: false,
        message: 'Invalid status. Must be one of: past, ongoing, future, cancelled'
      });
    }

    const skip = (page - 1) * limit;

    const projects = await Project.find({
      client: req.user._id,
      status: status
    })
      .populate('createdBy', 'name email')
      .populate('lastUpdatedBy', 'name email')
      .sort(sort)
      .skip(skip)
      .limit(parseInt(limit));

    const total = await Project.countDocuments({
      client: req.user._id,
      status: status
    });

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

// @desc    Get project statistics for client dashboard
// @route   GET /api/client/dashboard/stats
// @access  Private (Client)
router.get('/dashboard/stats', async (req, res, next) => {
  try {
    const clientId = req.user._id;

    // Get project counts by status
    const projectStats = await Project.aggregate([
      { $match: { client: clientId } },
      {
        $group: {
          _id: '$status',
          count: { $sum: 1 },
          avgProgress: { $avg: '$overallProgress' }
        }
      }
    ]);

    // Get recent projects (last 5)
    const recentProjects = await Project.find({ client: clientId })
      .sort('-updatedAt')
      .limit(5)
      .select('title status overallProgress timeline.endDate')
      .populate('createdBy', 'name');

    // Get ongoing projects with phases
    const ongoingProjects = await Project.find({
      client: clientId,
      status: 'ongoing'
    })
      .select('title overallProgress phases timeline')
      .sort('-updatedAt');

    // Calculate total budget
    const budgetStats = await Project.aggregate([
      { $match: { client: clientId } },
      {
        $group: {
          _id: '$status',
          totalBudget: { $sum: '$budget.amount' },
          avgBudget: { $avg: '$budget.amount' }
        }
      }
    ]);

    res.status(200).json({
      success: true,
      data: {
        projectStats,
        recentProjects,
        ongoingProjects,
        budgetStats
      }
    });
  } catch (error) {
    next(error);
  }
});

// @desc    Get project updates for client
// @route   GET /api/client/projects/:id/updates
// @access  Private (Client)
router.get('/projects/:id/updates', async (req, res, next) => {
  try {
    const { id } = req.params;
    const { page = 1, limit = 20 } = req.query;

    const project = await Project.findOne({
      _id: id,
      client: req.user._id
    })
      .populate('updates.createdBy', 'name email')
      .select('title status updates');

    if (!project) {
      return res.status(404).json({
        success: false,
        message: 'Project not found'
      });
    }

    // Filter only visible updates and sort by creation date (newest first)
    const visibleUpdates = project.updates
      .filter(update => update.isVisible)
      .sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt));

    // Pagination
    const skip = (page - 1) * limit;
    const paginatedUpdates = visibleUpdates.slice(skip, skip + parseInt(limit));

    res.status(200).json({
      success: true,
      count: paginatedUpdates.length,
      total: visibleUpdates.length,
      pagination: {
        page: parseInt(page),
        limit: parseInt(limit),
        pages: Math.ceil(visibleUpdates.length / limit)
      },
      data: {
        project: {
          id: project._id,
          title: project.title,
          status: project.status
        },
        updates: paginatedUpdates
      }
    });
  } catch (error) {
    next(error);
  }
});

module.exports = router;
