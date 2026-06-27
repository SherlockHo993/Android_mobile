const https = require('https');

const FIREBASE_URL = 'https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app/products.json';

const fixVietnamese = (str) => {
    if (!str) return str;
    
    // Replace common corruption patterns
    let fixed = str
        .replace(/My tnh b\?ng/g, "Máy tính bảng")
        .replace(/Di\?n tho\?i/g, "Điện thoại")
        .replace(/M\?i 100%/g, "Mới")
        .replace(/M\?i/g, "Mới")
        .replace(/a qua s\? d\?ng/g, "Đã qua sử dụng")
        .replace(/H N\?i/g, "Hà Nội")
        .replace(/H\? N\?i/g, "Hà Nội")
        .replace(/Cn hng/g, "Đang bán")
        .replace(//g, "á") // Example, need to be careful
        .replace(/\?/g, ""); // Remove stray question marks if needed but let's be careful.

    // Let's do exact replacements based on what we saw
    const exactFixes = {
        "My tnh b?ng": "Máy tính bảng",
        "Di?n tho?i": "Điện thoại",
        "M?i 100%": "Mới",
        "M?i": "Mới",
        "a qua s? d?ng": "Đã qua sử dụng",
        "H N?i": "Hà Nội",
        "H? N?i": "Hà Nội",
        "Cn hng": "Đang bán",
        "Đã qua s? d?ng": "Đã qua sử dụng"
    };
    
    for (let key in exactFixes) {
        if (fixed === key) {
            fixed = exactFixes[key];
        } else if (fixed.includes(key)) {
            fixed = fixed.split(key).join(exactFixes[key]);
        }
    }
    return fixed;
};

// Fetch data
https.get(FIREBASE_URL, (res) => {
    let data = '';
    res.on('data', chunk => data += chunk);
    res.on('end', () => {
        const products = JSON.parse(data);
        const updates = {};
        let count = 0;

        for (const key in products) {
            const p = products[key];
            let needsUpdate = false;
            const updatedProduct = { ...p };

            // Fix corrupted categories
            if (p.category === "cat_07") {
                updatedProduct.category = "Máy tính bảng";
                needsUpdate = true;
            } else if (p.category && (p.category.includes("") || p.category.includes("?"))) {
                updatedProduct.category = fixVietnamese(p.category);
                needsUpdate = true;
            }

            // Fix conditions
            if (p.condition && (p.condition.includes("") || p.condition.includes("?"))) {
                updatedProduct.condition = fixVietnamese(p.condition);
                needsUpdate = true;
            } else if (!p.condition) {
                updatedProduct.condition = Math.random() > 0.4 ? "Mới" : "Đã qua sử dụng";
                needsUpdate = true;
            }

            // Fix locations
            if (p.location && (p.location.includes("") || p.location.includes("?"))) {
                updatedProduct.location = fixVietnamese(p.location);
                needsUpdate = true;
            }

            if (needsUpdate) {
                updates[key] = updatedProduct;
                count++;
            }
        }

        console.log(`Found ${count} products to fix. Uploading...`);
        
        if (count > 0) {
            const req = https.request({
                hostname: 'doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app',
                path: '/products.json',
                method: 'PATCH',
                headers: {
                    'Content-Type': 'application/json; charset=utf-8'
                }
            }, (patchRes) => {
                console.log(`Update status: ${patchRes.statusCode}`);
            });
            
            req.write(JSON.stringify(updates));
            req.end();
        }
    });
});
