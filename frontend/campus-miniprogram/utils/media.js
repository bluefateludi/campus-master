const config = require('./config')

function join(kind, name) {
  if (!name) {
    return '/images/avatar.png'
  }
  const text = String(name)
  if (/^https?:\/\//i.test(text)) {
    return rewrite(text)
  }
  return config.fileApi + '/media/' + kind + '/' + encodeURIComponent(text)
}

function rewrite(url) {
  const picture = url.match(/\/data\/upload\/picture\/([^?#]+)/)
  if (picture) {
    return config.fileApi + '/media/picture/' + picture[1]
  }
  const images = url.match(/\/data\/upload\/images\/([^?#]+)/)
  if (images) {
    return config.fileApi + '/media/images/' + images[1]
  }
  if (/\/icon\/|\/show\/|back\.png|demo3\.png/.test(url)) {
    return '/images/avatar.png'
  }
  return url
}

module.exports = {
  picture: function (name) { return join('picture', name) },
  images: function (name) { return join('images', name) },
  rewrite: rewrite
}
