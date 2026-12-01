const webpackConfig = {
	mode: 'development',
	resolve: {
		extensions: ['.js', '.jsx', '.mjs', '.json'],
	},
	module: {
		rules: [
			{
				test: /\.[jt]sx?$/,
				exclude: /node_modules/,
				use: {
					loader: 'babel-loader',
					options: {
						presets: ['@babel/preset-env', ['@babel/preset-react', { runtime: 'automatic' }]],
					},
				},
			},
			{
				test: /\.css$/,
				use: ['style-loader', 'css-loader'],
			},
		],
	},
	devtool: 'inline-source-map',
};

module.exports = function (config) {
	config.set({
		basePath: '',
		frameworks: ['jasmine'],
		files: [
			{ pattern: 'src/**/*.test.js', watched: false, included: true, served: true },
			{ pattern: 'src/**/*.test.jsx', watched: false, included: true, served: true },
		],
		preprocessors: {
			'src/**/*.test.js': ['webpack', 'sourcemap'],
			'src/**/*.test.jsx': ['webpack', 'sourcemap'],
		},
		webpack: webpackConfig,
		reporters: ['progress', 'coverage'],
		coverageReporter: {
			type: 'text-summary',
			dir: 'coverage/',
		},
		port: 9876,
		colors: true,
		logLevel: config.LOG_INFO,
		autoWatch: true,
		browsers: ['jsdom'],
		browserNoActivityTimeout: 120000,
		singleRun: false,
		concurrency: Infinity,
	});
};
