// Aggressive production minification for minimal JS bundle size
if (config.mode === 'production') {
    const TerserPlugin = require('terser-webpack-plugin');
    config.devtool = false;
    delete config.output.library;
    delete config.output.libraryTarget;
    delete config.output.globalObject;
    config.optimization = config.optimization || {};
    config.optimization.minimize = true;
    config.optimization.minimizer = [
        new TerserPlugin({
            extractComments: false,
            terserOptions: {
                ecma: 2020,
                toplevel: true,
                compress: {
                    ecma: 2020,
                    passes: 2,
                    toplevel: true,
                    drop_console: true,
                },
                mangle: {
                    toplevel: true,
                },
                format: {
                    comments: false,
                },
            },
        }),
    ];
}
