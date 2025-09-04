const mongoose = require('mongoose');

const phaseSchema = new mongoose.Schema({
  name: {
    type: String,
    required: true,
    enum: ['Phase 1', 'Phase 2', 'Phase 3']
  },
  description: {
    type: String,
    required: true,
    trim: true
  },
  status: {
    type: String,
    enum: ['not-started', 'in-progress', 'completed', 'on-hold'],
    default: 'not-started'
  },
  startDate: {
    type: Date
  },
  endDate: {
    type: Date
  },
  estimatedDuration: {
    type: Number, // in days
    min: 1
  },
  actualDuration: {
    type: Number // in days
  },
  progress: {
    type: Number,
    min: 0,
    max: 100,
    default: 0
  },
  deliverables: [{
    name: String,
    description: String,
    isCompleted: {
      type: Boolean,
      default: false
    }
  }],
  notes: [{
    content: String,
    createdBy: {
      type: mongoose.Schema.Types.ObjectId,
      ref: 'User'
    },
    createdAt: {
      type: Date,
      default: Date.now
    }
  }]
}, {
  _id: true
});

const projectSchema = new mongoose.Schema({
  title: {
    type: String,
    required: [true, 'Please provide a project title'],
    trim: true,
    maxlength: [100, 'Title cannot be more than 100 characters']
  },
  description: {
    type: String,
    required: [true, 'Please provide a project description'],
    trim: true,
    maxlength: [1000, 'Description cannot be more than 1000 characters']
  },
  client: {
    type: mongoose.Schema.Types.ObjectId,
    ref: 'User',
    required: true
  },
  category: {
    type: String,
    enum: ['web-development', 'mobile-app', 'design', 'consulting', 'maintenance', 'other'],
    required: true
  },
  status: {
    type: String,
    enum: ['past', 'ongoing', 'future', 'cancelled'],
    required: true
  },
  priority: {
    type: String,
    enum: ['low', 'medium', 'high', 'urgent'],
    default: 'medium'
  },
  budget: {
    amount: {
      type: Number,
      min: 0
    },
    currency: {
      type: String,
      default: 'USD'
    }
  },
  timeline: {
    startDate: {
      type: Date,
      required: true
    },
    endDate: {
      type: Date,
      required: true
    },
    estimatedDuration: {
      type: Number, // in days
      min: 1
    }
  },
  phases: [phaseSchema],
  overallProgress: {
    type: Number,
    min: 0,
    max: 100,
    default: 0
  },
  technologies: [{
    type: String,
    trim: true
  }],
  team: [{
    member: {
      type: mongoose.Schema.Types.ObjectId,
      ref: 'User'
    },
    role: String
  }],
  documents: [{
    name: String,
    url: String,
    uploadedAt: {
      type: Date,
      default: Date.now
    }
  }],
  milestones: [{
    name: String,
    description: String,
    dueDate: Date,
    isCompleted: {
      type: Boolean,
      default: false
    },
    completedAt: Date
  }],
  updates: [{
    message: {
      type: String,
      required: true,
      trim: true,
      maxlength: [200, 'Update message cannot exceed 200 characters']
    },
    createdBy: {
      type: mongoose.Schema.Types.ObjectId,
      ref: 'User',
      required: true
    },
    createdAt: {
      type: Date,
      default: Date.now
    },
    isVisible: {
      type: Boolean,
      default: true
    }
  }],
  createdBy: {
    type: mongoose.Schema.Types.ObjectId,
    ref: 'User',
    required: true
  },
  lastUpdatedBy: {
    type: mongoose.Schema.Types.ObjectId,
    ref: 'User'
  }
}, {
  timestamps: true
});

// Middleware to calculate overall progress based on phases
projectSchema.pre('save', function(next) {
  if (this.phases && this.phases.length > 0) {
    const totalProgress = this.phases.reduce((sum, phase) => sum + phase.progress, 0);
    this.overallProgress = Math.round(totalProgress / this.phases.length);
  }
  next();
});

// Create indexes
projectSchema.index({ client: 1 });
projectSchema.index({ status: 1 });
projectSchema.index({ 'timeline.startDate': 1 });
projectSchema.index({ 'timeline.endDate': 1 });
projectSchema.index({ category: 1 });
projectSchema.index({ priority: 1 });

module.exports = mongoose.model('Project', projectSchema);
